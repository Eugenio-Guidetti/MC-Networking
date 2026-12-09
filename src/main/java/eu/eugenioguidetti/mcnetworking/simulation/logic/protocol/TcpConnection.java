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
    private static final int RETRANSMISSION_TIMEOUT = 2 * 20; // 2 secondi
    private static final int TIME_WAIT_TICKS = 2 * 20; // 2 secondi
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
                if (segment.flags().contains(TcpFlag.ACK) && !segment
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

                boolean hasFin = segment.flags().contains(TcpFlag.FIN);
                int expectedFinSeq = segment.sequenceNumber() + (segment.payload() != null ? segment.payload().getSizeInBytes() : 0);

                if (segment.payload() != null)
                {
                    processIncomingData(segment, hasFin);
                }

                if (hasFin && expectedFinSeq == this.ack)
                {
                    this.ack++;
                    sendFlags(EnumSet.of(TcpFlag.ACK));
                    if (ackReceived)
                    {
                        state = State.TIME_WAIT;
                    }
                    else
                    {
                        state = State.CLOSING;
                    }
                }
                else if (ackReceived)
                {
                    state = State.FIN_WAIT_2;
                }
            }

            case FIN_WAIT_2 ->
            {
                boolean hasFin = segment.flags().contains(TcpFlag.FIN);
                int expectedFinSeq = segment.sequenceNumber() + (segment.payload() != null ? segment.payload().getSizeInBytes() : 0);

                if (segment.payload() != null)
                {
                    processIncomingData(segment, hasFin);
                }

                if (hasFin && expectedFinSeq == this.ack)
                {
                    this.ack++;
                    sendFlags(EnumSet.of(TcpFlag.ACK));
                    state = State.TIME_WAIT;
                }
            }

            case CLOSING ->
            {
                if (segment.flags().contains(TcpFlag.ACK))
                {
                    processIncomingAck(segment.ackNumber());
                    if (this.sndUna == this.seq)
                    {
                        state = State.TIME_WAIT;
                    }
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
                    }
                }
            }

            case TIME_WAIT ->
            {
                if (segment.flags().contains(TcpFlag.FIN))
                {
                    sendFlags(EnumSet.of(TcpFlag.ACK));
                    closingTimeout = TIME_WAIT_TICKS;
                }
            }
        }
    }


    private void handleEstablished(@NonNull TcpSegment segment)
    {
        if (segment.flags().contains(TcpFlag.ACK))
        {
            processIncomingAck(segment.ackNumber());
        }

        boolean hasFin = segment.flags().contains(TcpFlag.FIN);
        int expectedFinSeq = segment.sequenceNumber() + (segment.payload() != null ? segment.payload().getSizeInBytes() : 0);

        if (segment.payload() != null)
        {
            processIncomingData(segment, hasFin);
        }

        if (hasFin && expectedFinSeq == this.ack)
        {
            this.ack++;
            sendFlags(EnumSet.of(TcpFlag.ACK));
            state = State.CLOSE_WAIT;

            // Notifica al job locale che il peer remoto ha chiuso la connessione
            sendTcpConnectionEventToJob(tcpL4Job -> tcpL4Job.onTcpConnectionClosed(this));
        }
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

            if (segment.flags().contains(TcpFlag.PSH))
            {
                handleIncomingPayload();
            }

            if (!suppressAck)
            {
                sendFlags(EnumSet.of(TcpFlag.ACK));
            }
        }
        else if (segment.sequenceNumber() < this.ack)
        {
            MCNetworking.LOGGER.warn("Ricevuto messaggio duplicato o fuori ordine");

            sendFlags(EnumSet.of(TcpFlag.ACK));
        }
    }

    public void send(@NonNull L7Payload payload)
    {
        List<L7Fragment> fragments = payload.fragment(GlobalConstants.L4_MSS);
        for (int i = 0; i < fragments.size(); i++)
        {
            boolean isLast = (i == fragments.size() - 1);
            sendQueue.offer(new OutgoingFragment(fragments.get(i), isLast));

            MCNetworking.LOGGER.info(fragments.get(i).toString());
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
        unackedQueue.offer(new UnackedSegment(segment, this.seq));
        l4Engine.sendSegment(segment, connectionKey.remoteIp());
    }

    private void sendFlags(@NonNull EnumSet<TcpFlag> flags)
    {
        TcpSegment segment = new TcpSegment(connectionKey.localPort(), connectionKey.remotePort(), this.seq, this.ack, flags, null);
        l4Engine.sendSegment(segment, connectionKey.remoteIp());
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

    private void setClosed()
    {
        if (state == State.CLOSED)
        {
            return;
        }

        state = State.CLOSED;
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

        if (oldest.ticksElapsed < RETRANSMISSION_TIMEOUT)
        {
            return;
        }

        oldest.retries++;

        if (oldest.retries >= MAX_RETRIES)
        {
            MCNetworking.LOGGER.warn("Connessione scaduta");
            setClosed();
            return;
        }

        // Ritrasmissione pacchetto perso
        MCNetworking.LOGGER.warn("Ritrasmissione pacchetto perso");

        oldest.ticksElapsed = 0;
        l4Engine.sendSegment(oldest.segment, connectionKey.remoteIp());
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
