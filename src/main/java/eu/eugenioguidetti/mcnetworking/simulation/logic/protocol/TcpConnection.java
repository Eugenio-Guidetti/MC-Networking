package eu.eugenioguidetti.mcnetworking.simulation.logic.protocol;

/*
Nome: Eugenio
Cognome: Guidetti
Data: 10/11/2026
 */

import eu.eugenioguidetti.mcnetworking.GlobalConstants;
import eu.eugenioguidetti.mcnetworking.MCNetworking;
import eu.eugenioguidetti.mcnetworking.simulation.logic.engines.endDevices.EndDeviceL4Engine;
import eu.eugenioguidetti.mcnetworking.simulation.logic.jobs.l4.L4Job;
import eu.eugenioguidetti.mcnetworking.simulation.logic.jobs.l4.TcpL4Job;
import eu.eugenioguidetti.mcnetworking.simulation.models.protocol.NetworkPayload;
import eu.eugenioguidetti.mcnetworking.simulation.models.protocol.l4.TcpConnectionKey;
import eu.eugenioguidetti.mcnetworking.simulation.models.protocol.l4.TcpFlag;
import eu.eugenioguidetti.mcnetworking.simulation.models.protocol.l4.TcpSegment;
import eu.eugenioguidetti.mcnetworking.simulation.models.protocol.l4.TransportProtocol;
import eu.eugenioguidetti.mcnetworking.simulation.models.protocol.l7.L7Fragment;
import eu.eugenioguidetti.mcnetworking.simulation.models.protocol.l7.L7Payload;
import org.jspecify.annotations.NonNull;

import java.util.*;
import java.util.function.Consumer;

/**
 *
 * @author Eugenio Guidetti
 */
public class TcpConnection
{
    private enum State
    {
        CLOSED,
        LISTEN, // Non usato: la mappa boundPorts di EndDeviceL4Engine svolge già questo ruolo meglio
        SYN_SENT,
        SYN_RECEIVED,
        ESTABLISHED,
        FIN_WAIT_1,
        FIN_WAIT_2,
        CLOSE_WAIT,
        CLOSING,
        LAST_ACK,
        TIME_WAIT
    }

    private record OutgoingFragment(L7Fragment fragment, boolean push)
    {
    }

    private static class UnackedSegment
    {
        final TcpSegment segment;
        final int endSeq;

        int ticksElapsed = 0;
        int retries = 0;

        UnackedSegment(TcpSegment segment, int endSeq)
        {
            this.segment = segment;
            this.endSeq = endSeq;
        }
    }

    private final TcpConnectionKey connectionKey;

    private State state = State.CLOSED;

    private boolean ackPending = false;
    private boolean finPending = false;

    // Contatori di sequenza e acknowledge
    private int sndUna;  // Primo byte non ancora riscontrato
    private int seq;     // Prossimo byte da spedire
    private int ack = 0; // Prossimo byte atteso in ricezione

    // Code per la ricostruzione del flusso
    private final Queue<OutgoingFragment> sendQueue = new ArrayDeque<>();
    private final Queue<L7Payload> receiveQueue = new ArrayDeque<>();

    private final Queue<UnackedSegment> unackedQueue = new ArrayDeque<>();
    private final Queue<L7Fragment> receiveBuffer = new ArrayDeque<>();

    // Timer per ritrasmissioni e timeout
    private static final int RETRANSMISSION_TIMEOUT = 5 * 20; // 5 secondi
    private static final int MAX_RETRANSMISSION_TIMEOUT = 20 * 20; // 20 secondi (tetto backoff)
    private static final int TIME_WAIT_TICKS = 5 * 20; // 5 secondi
    private static final int MAX_RETRIES = 5;
    private int closingTimeout = TIME_WAIT_TICKS;

    private static final int MAX_UNACKED_SEGMENTS = 8;

    private final EndDeviceL4Engine l4Engine;
    private final TcpManager tcpManager;

    private final static Random random = new Random();


    public TcpConnection(TcpConnectionKey connectionKey, EndDeviceL4Engine l4Engine, TcpManager tcpManager)
    {
        this.connectionKey = connectionKey;
        this.seq = getRandomInitialSequenceNumber();
        this.sndUna = this.seq;
        this.l4Engine = l4Engine;
        this.tcpManager = tcpManager;
    }

    public void open()
    {
        sendControlSegment(EnumSet.of(TcpFlag.SYN));
        state = State.SYN_SENT;
    }

    public void onSegmentReceived(@NonNull TcpSegment segment)
    {
        if (segment.flags().contains(TcpFlag.RST))
        {
            // Autodistruzione: quando viene ricevuto il flag di reset la connessione si interrompe
            setClosed();
            return;
        }

        switch (state)
        {
            // Passive Open Server (LISTEN non viene usato)
            case CLOSED, LISTEN ->
            {
                if (segment.flags().equals(EnumSet.of(TcpFlag.SYN)))
                {
                    this.ack = segment.sequenceNumber() + 1;
                    sendControlSegment(EnumSet.of(TcpFlag.SYN, TcpFlag.ACK));
                    state = State.SYN_RECEIVED;
                }
            }

            // Active Open Client
            case SYN_SENT ->
            {
                if (segment.flags().contains(TcpFlag.SYN) && segment.flags().contains(TcpFlag.ACK) && segment.ackNumber() == this.seq)
                {
                    processIncomingAck(segment.ackNumber());
                    this.ack = segment.sequenceNumber() + 1;

                    sendFlags(EnumSet.of(TcpFlag.ACK));

                    state = State.ESTABLISHED;
                    sendTcpConnectionEventToJob(tcpL4Job -> tcpL4Job.onTcpConnectionEstablished(this));
                    flushSendQueue();
                }
            }

            case SYN_RECEIVED ->
            {
                if (segment.flags().equals(EnumSet.of(TcpFlag.SYN)) && segment.sequenceNumber() + 1 == this.ack)
                {
                    // SYN+ACK perso
                    if (!unackedQueue.isEmpty())
                    {
                        retransmitSegment(unackedQueue.peek());
                    }
                }
                else if (segment.flags().contains(TcpFlag.ACK) && !segment
                        .flags()
                        .contains(TcpFlag.SYN) && segment.ackNumber() == this.seq && segment.sequenceNumber() == this.ack)
                {
                    processIncomingAck(segment.ackNumber());
                    state = State.ESTABLISHED;

                    sendTcpConnectionEventToJob(tcpL4Job -> tcpL4Job.onTcpConnectionEstablished(this));
                    flushSendQueue();

                    // Il client qua può già aver inviato un payload
                    if (segment.payload() != null)
                    {
                        processIncomingData(segment, false);
                    }
                }
            }

            case ESTABLISHED -> handleEstablished(segment);

            case FIN_WAIT_1 ->
            {
                boolean ackReceived = false;
                if (segment.flags().contains(TcpFlag.ACK))
                {
                    processIncomingAck(segment.ackNumber());
                    ackReceived = this.sndUna == this.seq;
                }

                if (processDataAndCheckFin(segment))
                {
                    if (ackReceived)
                    {
                        enterTimeWait();
                    }
                    else
                    {
                        state = State.CLOSING;
                    }
                }
                else if (ackReceived && state == State.FIN_WAIT_1)
                {
                    state = State.FIN_WAIT_2;
                }
            }

            case FIN_WAIT_2 ->
            {
                if (processDataAndCheckFin(segment))
                {
                    enterTimeWait();
                }
            }

            case CLOSE_WAIT ->
            {
                if (segment.flags().contains(TcpFlag.ACK))
                {
                    processIncomingAck(segment.ackNumber());
                }

                if (isDuplicateFin(segment))
                {
                    sendFlags(EnumSet.of(TcpFlag.ACK));
                }
            }

            case CLOSING ->
            {
                if (segment.flags().contains(TcpFlag.ACK))
                {
                    processIncomingAck(segment.ackNumber());
                    if (this.sndUna == this.seq)
                    {
                        enterTimeWait();
                    }
                }

                if (isDuplicateFin(segment))
                {
                    sendFlags(EnumSet.of(TcpFlag.ACK));
                }
            }

            case LAST_ACK ->
            {
                if (segment.flags().contains(TcpFlag.ACK))
                {
                    processIncomingAck(segment.ackNumber());
                    if (this.sndUna == this.seq)
                    {
                        setClosed();
                        return;
                    }
                }

                if (isDuplicateFin(segment))
                {
                    sendFlags(EnumSet.of(TcpFlag.ACK));
                }
            }

            case TIME_WAIT ->
            {
                if (isDuplicateFin(segment))
                {
                    sendFlags(EnumSet.of(TcpFlag.ACK));
                    closingTimeout = TIME_WAIT_TICKS;
                }
            }
        }
    }


    private void handleEstablished(@NonNull TcpSegment segment)
    {
        if (segment.flags().contains(TcpFlag.SYN) && segment.flags().contains(TcpFlag.ACK) && segment.sequenceNumber() + 1 == this.ack)
        {
            // 3° ACK handshake perso
            sendFlags(EnumSet.of(TcpFlag.ACK));
            return;
        }

        if (segment.flags().contains(TcpFlag.ACK))
        {
            processIncomingAck(segment.ackNumber());
        }

        if (processDataAndCheckFin(segment))
        {
            if (state == State.ESTABLISHED)
            {
                state = State.CLOSE_WAIT;

                // Notifica al job locale che il peer remoto ha chiuso la connessione
                sendTcpConnectionEventToJob(tcpL4Job -> tcpL4Job.onTcpPeerClosed(this));
            }
            else if (state == State.FIN_WAIT_1)
            {
                state = State.CLOSING;
            }
        }
    }

    /**
     * Se il segmento contiene un FIN valido in ordine FIN: incrementa this.ack, invia l'ACK finale e restituisce true.
     */
    private boolean processDataAndCheckFin(@NonNull TcpSegment segment)
    {
        boolean hasFin = segment.flags().contains(TcpFlag.FIN);
        int payloadSize = (segment.payload() != null) ? segment.payload().getSizeInBytes() : 0;
        int expectedFinSeq = segment.sequenceNumber() + payloadSize;

        if (segment.payload() != null)
        {
            processIncomingData(segment, hasFin);
        }

        if (state == State.CLOSED)
        {
            return false;
        }

        if (hasFin && expectedFinSeq == this.ack)
        {
            this.ack++;
            sendFlags(EnumSet.of(TcpFlag.ACK));
            return true;
        }

        return false;
    }

    private boolean isDuplicateFin(@NonNull TcpSegment segment)
    {
        int payloadSize = (segment.payload() != null) ? segment.payload().getSizeInBytes() : 0;
        return segment.flags().contains(TcpFlag.FIN) && (segment.sequenceNumber() + payloadSize) < this.ack;
    }

    private void processIncomingAck(int incomingAck)
    {
        if (incomingAck > sndUna && incomingAck <= seq)
        {
            sndUna = incomingAck;

            while (!unackedQueue.isEmpty() && unackedQueue.peek().endSeq <= sndUna)
            {
                // Segmento ricevuto totalmente
                unackedQueue.poll();
            }

            if (!unackedQueue.isEmpty())
            {
                unackedQueue.peek().ticksElapsed = 0;
            }

            flushSendQueue();
        }
    }

    private void processIncomingData(@NonNull TcpSegment segment, boolean suppressAck)
    {
        L7Fragment fragment = segment.payload();
        if (fragment == null)
        {
            return;
        }

        if (segment.sequenceNumber() == this.ack)
        {
            this.ack += fragment.getSizeInBytes();
            receiveBuffer.offer(fragment);

            ackPending = !suppressAck;

            if (segment.flags().contains(TcpFlag.PSH))
            {
                handleIncomingPayload();
            }

            if (ackPending && state != State.CLOSED)
            {
                sendFlags(EnumSet.of(TcpFlag.ACK));
            }
        }
        else
        {
            MCNetworking.LOGGER.warn("Ricevuto messaggio duplicato o fuori ordine");

            sendFlags(EnumSet.of(TcpFlag.ACK));
        }
    }

    public void send(@NonNull L7Payload payload)
    {
        if (finPending || (state != State.SYN_SENT && state != State.SYN_RECEIVED && state != State.ESTABLISHED && state != State.CLOSE_WAIT))
        {
            MCNetworking.LOGGER.warn("Impossibile inviare dati nello stato {} (finPending={})", state, finPending);
            return;
        }

        List<L7Fragment> fragments = payload.fragment(GlobalConstants.L4_MSS);
        for (int i = 0; i < fragments.size(); i++)
        {
            boolean isLast = (i == fragments.size() - 1);
            sendQueue.offer(new OutgoingFragment(fragments.get(i), isLast));
        }

        flushSendQueue();
    }

    private void flushSendQueue()
    {
        if (state != State.ESTABLISHED && state != State.CLOSE_WAIT)
        {
            return;
        }

        while (!sendQueue.isEmpty() && unackedQueue.size() < MAX_UNACKED_SEGMENTS)
        {
            OutgoingFragment outgoing = sendQueue.poll();
            EnumSet<TcpFlag> flags = EnumSet.of(TcpFlag.ACK);
            if (outgoing.push())
            {
                flags.add(TcpFlag.PSH);
            }

            TcpSegment segment = new TcpSegment(connectionKey.localPort(),
                                                connectionKey.remotePort(),
                                                this.seq,
                                                this.ack,
                                                flags,
                                                outgoing.fragment());

            this.seq += outgoing.fragment().getSizeInBytes();
            ackPending = false;
            unackedQueue.offer(new UnackedSegment(segment, this.seq));
            l4Engine.sendSegment(segment, connectionKey.remoteIp());
        }

        if (finPending && sendQueue.isEmpty())
        {
            finPending = false;
            sendControlSegment(EnumSet.of(TcpFlag.FIN, TcpFlag.ACK));
            state = (state == State.ESTABLISHED) ? State.FIN_WAIT_1 : State.LAST_ACK;
        }
    }

    private void sendControlSegment(@NonNull EnumSet<TcpFlag> flags)
    {
        int ackToSend = flags.contains(TcpFlag.ACK) ? this.ack : 0;
        TcpSegment segment = new TcpSegment(connectionKey.localPort(), connectionKey.remotePort(), this.seq, ackToSend, flags, null);

        this.seq++;

        if (flags.contains(TcpFlag.ACK))
        {
            ackPending = false;
        }

        unackedQueue.offer(new UnackedSegment(segment, this.seq));
        l4Engine.sendSegment(segment, connectionKey.remoteIp());
    }

    private void sendFlags(@NonNull EnumSet<TcpFlag> flags)
    {
        int ackToSend = flags.contains(TcpFlag.ACK) ? this.ack : 0;
        TcpSegment segment = new TcpSegment(connectionKey.localPort(), connectionKey.remotePort(), this.seq, ackToSend, flags, null);

        if (flags.contains(TcpFlag.ACK))
        {
            ackPending = false;
        }

        l4Engine.sendSegment(segment, connectionKey.remoteIp());
    }

    private void retransmitSegment(@NonNull UnackedSegment unacked)
    {
        // Sistema il numero dell'ack del pacchetto che si è perso prima di re-inviarlo (se serve)

        TcpSegment original = unacked.segment;
        TcpSegment toSend = original;

        if (original.flags().contains(TcpFlag.ACK))
        {
            if (original.ackNumber() != this.ack)
            {
                toSend = new TcpSegment(connectionKey.localPort(),
                                        connectionKey.remotePort(),
                                        original.sequenceNumber(),
                                        this.ack,
                                        original.flags(),
                                        original.payload());
            }
            ackPending = false;
        }

        unacked.ticksElapsed = 0;
        l4Engine.sendSegment(toSend, connectionKey.remoteIp());
    }

    private void handleIncomingPayload()
    {
        if (receiveBuffer.isEmpty())
        {
            return;
        }

        L7Payload payload = receiveBuffer.peek().originalPayload();
        receiveBuffer.clear();

        receiveQueue.offer(payload);
        sendTcpConnectionEventToJob(tcpL4Job -> tcpL4Job.onTcpDataReceived(this));
    }

    public void close()
    {
        if (state == State.CLOSED || state == State.LISTEN)
        {
            setClosed();
            return;
        }

        if (state == State.SYN_SENT || state == State.SYN_RECEIVED)
        {
            sendFlags(EnumSet.of(TcpFlag.RST));
            setClosed();
            return;
        }

        if (state != State.ESTABLISHED && state != State.CLOSE_WAIT)
        {
            return;
        }

        if (!sendQueue.isEmpty())
        {
            finPending = true;
            return;
        }

        sendControlSegment(EnumSet.of(TcpFlag.FIN, TcpFlag.ACK));

        state = (state == State.ESTABLISHED) ? State.FIN_WAIT_1 : State.LAST_ACK;
    }

    private void enterTimeWait()
    {
        state = State.TIME_WAIT;
        closingTimeout = TIME_WAIT_TICKS;
    }

    private void setClosed()
    {
        if (state == State.CLOSED)
        {
            return;
        }

        state = State.CLOSED;
        ackPending = false;
        finPending = false;
        unackedQueue.clear();
        sendQueue.clear();
        receiveBuffer.clear();
        sendTcpConnectionEventToJob(tcpL4Job -> tcpL4Job.onTcpConnectionClosed(this));
        tcpManager.removeConnection(connectionKey);
    }


    public NetworkPayload pollPayload()
    {
        return receiveQueue.poll();
    }


    private void sendTcpConnectionEventToJob(@NonNull Consumer<TcpL4Job> eventAction)
    {
        Optional<L4Job> optionalL4Job = l4Engine.getL4JobByPortKey(new EndDeviceL4Engine.PortKey(this.connectionKey.localPort(),
                                                                                                 TransportProtocol.TCP));

        if (optionalL4Job.isEmpty() || !(optionalL4Job.get() instanceof TcpL4Job tcpL4Job))
        {
            return;
        }

        eventAction.accept(tcpL4Job);
    }


    public void tick()
    {
        if (state == State.TIME_WAIT)
        {
            closingTimeout--;

            if (closingTimeout <= 0)
            {
                setClosed();
            }

            return;
        }

        if (unackedQueue.isEmpty())
        {
            return;
        }

        UnackedSegment oldest = unackedQueue.peek();
        oldest.ticksElapsed++;

        long currentTimeout = Math.min((long) RETRANSMISSION_TIMEOUT << oldest.retries, MAX_RETRANSMISSION_TIMEOUT);
        if (oldest.ticksElapsed < currentTimeout)
        {
            return;
        }

        oldest.retries++;

        if (oldest.retries > MAX_RETRIES)
        {
            MCNetworking.LOGGER.warn("Connessione scaduta");
            setClosed();
            return;
        }

        // Ritrasmissione pacchetto perso
        MCNetworking.LOGGER.warn("Ritrasmissione pacchetto perso");

        retransmitSegment(oldest);
    }


    public static int getRandomInitialSequenceNumber()
    {
        return random.nextInt(0, 1_000_000);
    }


    public TcpConnectionKey getConnectionKey()
    {
        return connectionKey;
    }
}
