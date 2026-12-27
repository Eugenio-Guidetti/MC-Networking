package eu.eugenioguidetti.mcnetworking.simulation.logic.jobs;

/*
Nome: Eugenio
Cognome: Guidetti
Data: 21/07/2026
 */

import eu.eugenioguidetti.mcnetworking.MCNetworking;
import eu.eugenioguidetti.mcnetworking.block.entity.NetworkingBlockEntity;
import eu.eugenioguidetti.mcnetworking.terminal.ConsoleSession;
import eu.eugenioguidetti.mcnetworking.terminal.TerminalCache;
import eu.eugenioguidetti.mcnetworking.terminal.TerminalSignal;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import org.jspecify.annotations.NonNull;

import static eu.eugenioguidetti.mcnetworking.GlobalConstants.MAX_JOBS;

/**
 *
 * @author Eugenio Guidetti
 */
public abstract class Job
{
    protected volatile TerminalSignal receivedSignal = null;
    protected int jobId = -1;
    private volatile boolean running = false;

    protected final NetworkingBlockEntity netEntity;
    protected ConsoleSession session;

    protected Job(NetworkingBlockEntity netEntity)
    {
        this.netEntity = netEntity;
    }

    /**
     * @return true se il job è completato o terminato
     */
    public final boolean tick()
    {
        if (jobId == -1)
        {
            return false;
        }

        if (receivedSignal == TerminalSignal.SIGINT || receivedSignal == TerminalSignal.SIGTERM)
        {
            terminate();
            return true;
        }

        try
        {
            if (!running || internalTick())
            {
                terminate();
                return true;
            }
        }
        catch (RuntimeException e)
        {
            terminate();
            session.sendError(Component.translatable("mcnetworking.cli.job_error_format", this.getClass().getSimpleName()), e);
            MCNetworking.LOGGER.error("Errore job", e);
        }

        return false;
    }

    protected final void terminate()
    {
        if (!running)
        {
            return;
        }

        running = false;
        onTerminate();
    }

    protected abstract boolean internalTick();

    public void handleSignal(@NonNull TerminalSignal signal)
    {
        this.receivedSignal = signal;
    }

    protected void onStart()
    {
    }

    protected void onTerminate()
    {
    }

    public final void setId(int jobId) throws RuntimeException
    {
        if (jobId <= 0 || jobId > MAX_JOBS)
        {
            throw new IllegalStateException("jobId invalido");
        }
        if (this.jobId != -1)
        {
            throw new IllegalStateException("jobId già assegnato");
        }

        this.jobId = jobId;
        this.running = true;

        if (this.netEntity.getLevel() instanceof ServerLevel)
        {
            this.session = TerminalCache.getOrCreateSession(this.netEntity).session();
        }

        session.updateOutput();

        try
        {
            onStart();
        }
        catch (RuntimeException e)
        {
            terminate();
            MCNetworking.LOGGER.error("Errore job", e);
            throw e;
        }
    }

    public int getJobId()
    {
        return jobId;
    }

    public boolean isRunning()
    {
        return running;
    }

    public TerminalSignal getReceivedSignal()
    {
        return receivedSignal;
    }

    @Override
    public String toString()
    {
        return this.getClass().getSimpleName() + ": " + "running=" + running + ", jobId=" + jobId + "\n";
    }
}