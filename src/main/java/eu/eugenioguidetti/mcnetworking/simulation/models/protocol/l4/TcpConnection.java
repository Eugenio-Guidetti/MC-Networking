package eu.eugenioguidetti.mcnetworking.simulation.models.protocol.l4;

/*
Nome: Eugenio
Cognome: Guidetti
Data: 10/11/2026
 */

import eu.eugenioguidetti.mcnetworking.simulation.logic.engines.endDevices.EndDeviceL4Engine;
import eu.eugenioguidetti.mcnetworking.simulation.logic.protocol.TcpManager;
import eu.eugenioguidetti.mcnetworking.simulation.models.protocol.NetworkPayload;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.ArrayDeque;
import java.util.EnumSet;
import java.util.Queue;
import java.util.Random;

/**
 *
 * @author Eugenio Guidetti
 */
public class TcpConnection
{
    public enum State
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

    private final TcpConnectionKey connectionKey;

    private State state = State.CLOSED;

    // Contatori di sequenza e acknowledge
    private int seq;
    private int ack = 0;

    private final Queue<NetworkPayload> sendQueue;

    // Code per la ricostruzione del flusso
    private final Queue<TcpSegment> sendBuffer;
    private final Queue<TcpSegment> receiveBuffer;

    // Timer per ritrasmissioni e timeout
    private final int retransmissionTimerTicks = 0;
    private static final int RETRANSMISSION_TIMEOUT = 2 * 20; // 2 secondi

    private final EndDeviceL4Engine l4Engine;
    private final TcpManager tcpManager;

    private final static Random random = new Random();


    public TcpConnection(TcpConnectionKey connectionKey, EndDeviceL4Engine l4Engine, TcpManager tcpManager)
    {
        this.connectionKey = connectionKey;

        this.seq = getRandomInitialSequenceNumber();

        this.sendQueue = new ArrayDeque<>();
        this.sendBuffer = new ArrayDeque<>();
        this.receiveBuffer = new ArrayDeque<>();

        this.l4Engine = l4Engine;
        this.tcpManager = tcpManager;
    }

    public void sendSynSegment()
    {
        TcpSegment segment = new TcpSegment(connectionKey.localPort(), connectionKey.remotePort(), seq, 0, EnumSet.of(TcpFlag.SYN), null);

        l4Engine.sendSegment(segment, connectionKey.remoteIp());

        state = State.SYN_SENT;
    }

    public void onSegmentReceived(@NonNull TcpSegment segment)
    {
        if (segment.flags().contains(TcpFlag.RST))
        {
            // Autodistruzione: quando viene ricevuto il flag di reset la connessione si interrompe
            state = State.CLOSED;
            tcpManager.removeConnection(connectionKey);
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

                    TcpSegment synAckSegment = new TcpSegment(connectionKey.localPort(),
                                                              connectionKey.remotePort(),
                                                              seq,
                                                              ack,
                                                              EnumSet.of(TcpFlag.SYN, TcpFlag.ACK),
                                                              null);
                    l4Engine.sendSegment(synAckSegment, connectionKey.remoteIp());

                    state = State.SYN_RECEIVED;
                }
            }

            // Active Open Client
            case SYN_SENT ->
            {
                if (segment.flags().contains(TcpFlag.SYN) && segment
                        .flags()
                        .contains(TcpFlag.ACK) && segment.ackNumber() == this.seq + 1 && segment.sequenceNumber() == this.ack)
                {
                    this.seq = segment.ackNumber();
                    this.ack = segment.sequenceNumber() + 1;

                    TcpSegment ackSegment = new TcpSegment(connectionKey.localPort(),
                                                           connectionKey.remotePort(),
                                                           seq,
                                                           ack,
                                                           EnumSet.of(TcpFlag.ACK),
                                                           null);

                    l4Engine.sendSegment(ackSegment, connectionKey.remoteIp());

                    state = State.ESTABLISHED;

                    // TODO: (TcpSocketListener.onTcpConnectionEstablished())

                    flushSendQueue();
                }
            }

            case SYN_RECEIVED ->
            {
                if (segment.flags().contains(TcpFlag.ACK) && !segment
                        .flags()
                        .contains(TcpFlag.SYN) && segment.ackNumber() == this.seq + 1 && segment.sequenceNumber() == this.ack)
                {
                    this.seq = segment.ackNumber();

                    // TODO: (TcpSocketListener.onTcpConnectionEstablished())

                    state = State.ESTABLISHED;

                    // Il client qua può già aver inviato un payload
                    if (segment.payload() != null)
                    {
                        handleIncomingPayload(segment.payload());
                    }

                    flushSendQueue();
                }
            }

            /*
            TODO:
             - Gestione scambio dati e ACK (5)
             - Stati di chiusura FIN_WAIT / CLOSE_WAIT / TIME_WAIT (6)
            */
        }
    }


    public void enqueuePayload(NetworkPayload payload)
    {
        sendQueue.offer(payload);
    }

    private void flushSendQueue()
    {
        if (state != State.ESTABLISHED)
        {
            return;
        }

        for (NetworkPayload payload : sendQueue)
        {
            send(payload);
        }
    }

    public void send(NetworkPayload payload)
    {
        if (state != State.ESTABLISHED)
        {
            enqueuePayload(payload);
        }

        // TODO: Inviare effettivamente il payload
    }

    private void handleIncomingPayload(@Nullable NetworkPayload payload)
    {
        // TODO: Manda al job giusto il suo payload completo (TcpSocketListener.onTcpDataReceived())

    }

    public void close()
    {
        // TODO: Four way teardown (TcpSocketListener.onTcpConnectionClosed())
    }

    public void tick()
    {
        // TODO: Timeout connessioni
    }


    public static int getRandomInitialSequenceNumber()
    {
        return random.nextInt(0, 1_000_000);
    }
}
