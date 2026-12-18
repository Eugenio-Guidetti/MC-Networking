package eu.eugenioguidetti.mcnetworking.simulation.models.protocol.l7;

/*
Nome: Eugenio
Cognome: Guidetti
Data: 16/12/2026
 */

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 *
 * @author Eugenio Guidetti
 */
public abstract class AbstractHttpMessage implements L7Payload
{
    private final Map<String, String> headers;
    private final @Nullable String body;

    protected AbstractHttpMessage()
    {
        this.headers = Map.of();
        this.body = null;
    }

    protected AbstractHttpMessage(@NonNull Builder<?, ?> builder)
    {
        this.headers = Collections.unmodifiableMap(builder.headers);
        this.body = builder.body;
    }


    protected abstract @NonNull String getFirstLine();

    @Override
    public int getSizeInBytes()
    {
        return getDisplayString().length();
    }

    @Override
    public @NonNull String getDisplayString()
    {
        StringBuilder sb = new StringBuilder();
        sb.append(getFirstLine()).append("\n");

        for (var entry : headers.entrySet())
        {
            sb.append(entry.getKey()).append(": ").append(entry.getValue()).append("\n");
        }

        if (body != null)
        {
            sb.append("\n").append(body);
        }

        return sb.toString();
    }

    @Override
    public @NonNull String toString()
    {
        return this.getClass().getSimpleName() + ":\n" + getDisplayString();
    }

    public abstract static class Builder<T extends AbstractHttpMessage, B extends Builder<T, B>>
    {
        private final Map<String, String> headers = new HashMap<>();
        private @Nullable String body;

        protected abstract @NonNull B self();

        public @NonNull B addHeader(@NonNull String key, @NonNull String value)
        {
            if (headers.containsKey(key))
            {
                throw new IllegalArgumentException("Header " + key + " già aggiunto (vale " + headers.get(key) + ")");
            }

            headers.put(key, value);
            return self();
        }

        public @NonNull B body(@Nullable String body)
        {
            this.body = body;
            return self();
        }

        public abstract @NonNull T build();
    }
}
