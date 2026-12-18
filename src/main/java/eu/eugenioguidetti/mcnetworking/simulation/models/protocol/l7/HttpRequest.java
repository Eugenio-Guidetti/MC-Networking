package eu.eugenioguidetti.mcnetworking.simulation.models.protocol.l7;

/*
Nome: Eugenio
Cognome: Guidetti
Data: 12/12/2026
 */

import org.jspecify.annotations.NonNull;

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
        public @NonNull Builder body(String body)
        {
            if (this.method == HttpRequest.HttpMethod.GET || this.method == HttpRequest.HttpMethod.DELETE)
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


