package com.decathlon.cucumber.utils;

import io.restassured.filter.Filter;
import io.restassured.filter.FilterContext;
import io.restassured.response.Response;
import io.restassured.specification.FilterableRequestSpecification;
import io.restassured.specification.FilterableResponseSpecification;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * RestAssured {@link Filter} that logs every outbound request as a copy-pasteable
 * {@code curl} command using {@code --data} (instead of {@code --data-binary}).
 */
public class CurlLoggingFilter implements Filter {

    private static final Logger log = LoggerFactory.getLogger(CurlLoggingFilter.class);

    @Override
    public Response filter(FilterableRequestSpecification requestSpec,
                           FilterableResponseSpecification responseSpec,
                           FilterContext ctx) {
        log.info(toCurl(requestSpec));
        return ctx.next(requestSpec, responseSpec);
    }

    private String toCurl(FilterableRequestSpecification req) {
        StringBuilder sb = new StringBuilder("curl '").append(req.getURI()).append("'");

        req.getHeaders().forEach(h ->
                sb.append(" -H '").append(h.getName()).append(": ").append(h.getValue()).append("'"));

        Object body = req.getBody();
        if (body != null) {
            String bodyStr = body.toString().replace("'", "'\\''");
            sb.append(" --data '").append(bodyStr).append("'");
        }

        sb.append(" --compressed -k -v");
        return sb.toString();
    }
}

