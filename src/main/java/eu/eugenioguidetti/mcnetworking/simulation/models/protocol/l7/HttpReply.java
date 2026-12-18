package eu.eugenioguidetti.mcnetworking.simulation.models.protocol.l7;

/*
Nome: Eugenio
Cognome: Guidetti
Data: 16/12/2026
 */

import org.jspecify.annotations.NonNull;

import static eu.eugenioguidetti.mcnetworking.GlobalConstants.httpVersion;

/**
 *
 * @author Eugenio Guidetti
 */
public class HttpReply extends AbstractHttpMessage
{
    private final int statusCode;
    private final String statusMessage;

    public HttpReply(int statusCode, String statusMessage)
    {
        super();

        this.statusCode = statusCode;
        this.statusMessage = statusMessage;
    }

    protected HttpReply(@NonNull Builder builder)
    {
        super(builder);

        this.statusCode = builder.statusCode;
        this.statusMessage = builder.statusMessage;
    }


    public int getStatusCode()
    {
        return statusCode;
    }

    public @NonNull String getStatusMessage()
    {
        return statusMessage;
    }

    @Override
    protected @NonNull String getFirstLine()
    {
        return httpVersion + " " + statusCode + " " + statusMessage + "\n";
    }


    public static @NonNull Builder builder(int statusCode, @NonNull String statusMessage)
    {
        return new Builder(statusCode, statusMessage);
    }

    public static class Builder extends AbstractHttpMessage.Builder<HttpReply, Builder>
    {
        private final int statusCode;
        private final String statusMessage;

        private Builder(int statusCode, @NonNull String statusMessage)
        {
            this.statusCode = statusCode;
            this.statusMessage = statusMessage;
        }

        @Override
        protected @NonNull Builder self()
        {
            return this;
        }

        @Override
        public @NonNull HttpReply build()
        {
            return new HttpReply(this);
        }
    }
}
