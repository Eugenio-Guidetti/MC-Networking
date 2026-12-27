package eu.eugenioguidetti.mcnetworking.simulation.models.protocol.l7;

/*
Nome: Eugenio
Cognome: Guidetti
Data: 12/12/2026
 */

import eu.eugenioguidetti.mcnetworking.Utils;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.Map;

import static eu.eugenioguidetti.mcnetworking.GlobalConstants.httpVersion;

/**
 *
 * @author Eugenio Guidetti
 */
public class HttpRequest extends AbstractHttpMessage
{
    public enum HttpMethod
    {
        GET,
        POST,
        PUT,
        DELETE,
    }

    private final HttpMethod method;
    private final String uri;

    public HttpRequest(HttpMethod method, String uri)
    {
        super();

        this.method = method;
        this.uri = uri;
    }

    private HttpRequest(@NonNull Builder builder)
    {
        super(builder);

        this.method = builder.method;
        this.uri = builder.uri;
    }


    public HttpMethod getMethod()
    {
        return method;
    }

    public String getUri()
    {
        return uri;
    }

    public String getPath()
    {
        int queryIdx = this.uri.indexOf('?');
        return (queryIdx >= 0) ? this.uri.substring(0, queryIdx) : this.uri;
    }

    public Map<String, String> queryToMap()
    {
        int queryIdx = this.uri.indexOf('?');

        if (queryIdx == -1)
        {
            return Map.of();
        }

        return Utils.queryToMap(this.uri.substring(queryIdx + 1));
    }


    @Override
    public @NonNull String getFirstLine()
    {
        return method + " " + uri + " " + httpVersion + "\n";
    }


    public static @NonNull Builder builder(HttpMethod method, String uri)
    {
        return new Builder(method, uri);
    }

    public static class Builder extends AbstractHttpMessage.Builder<HttpRequest, HttpRequest.Builder>
    {
        private final HttpMethod method;
        private final String uri;

        private Builder(HttpRequest.HttpMethod method, String uri)
        {
            this.method = method;
            this.uri = uri;
        }

        @Override
        protected @NonNull Builder self()
        {
            return this;
        }

        @Override
        public @NonNull Builder body(@Nullable String body)
        {
            if (body != null && (this.method == HttpRequest.HttpMethod.GET || this.method == HttpRequest.HttpMethod.DELETE))
            {
                throw new IllegalStateException("Il metodo " + this.method + " non accetta un body");
            }

            return super.body(body);
        }

        @Override
        public @NonNull HttpRequest build()
        {
            return new HttpRequest(this);
        }
    }
}


