package com.supptic.spamguard.network;

import static org.junit.Assert.assertEquals;

import java.net.UnknownHostException;

import org.junit.Test;

public final class ApiErrorMessageTest {
    @Test
    public void includesExceptionTypeAndMessage() {
        String message = ApiErrorMessage.from(
                new UnknownHostException("No address associated with hostname")
        );

        assertEquals(
                "UnknownHostException: No address associated with hostname",
                message
        );
    }
}
