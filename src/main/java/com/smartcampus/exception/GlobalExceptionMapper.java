package com.smartcampus.exception;

import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Logger;
import javax.ws.rs.WebApplicationException;

@Provider
public class GlobalExceptionMapper implements ExceptionMapper<Throwable> {

    private static final Logger LOGGER = Logger.getLogger(GlobalExceptionMapper.class.getName());

    @Override
    public Response toResponse(Throwable ex) {

        // if thers a HTTP response let it through
        if (ex instanceof WebApplicationException) {
            WebApplicationException wae = (WebApplicationException) ex;
            
            // Only intercept if no response body exists
            if (wae.getResponse().hasEntity()) {
                return wae.getResponse();
            }
        }

        // log full error (server side only)
        LOGGER.severe("Unhandl exception: " + ex.getClass().getName() + " - " + ex.getMessage());

        Map<String, Object> body = new HashMap<>();
        
        body.put("status", 500);
        body.put("error", "Internal Server Error");
        body.put("message", " Unexpected error occurred ");

        return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
            .type(MediaType.APPLICATION_JSON)
            .entity(body)
            .build();
    }
}