package com.bybit.api.client.service;

import com.bybit.api.client.exception.BybitApiException;
import com.bybit.api.client.impl.BybitApiCallbackAdapter;
import com.bybit.api.client.restApi.BybitApiCallback;
import okhttp3.MediaType;
import okhttp3.ResponseBody;
import org.junit.Test;
import retrofit2.Call;
import retrofit2.Response;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class HttpErrorStatusTest {
    private Response<Object> errorResponse(int status, String body) {
        return Response.error(status, ResponseBody.create(body, MediaType.parse("application/json")));
    }

    @Test
    public void synchronousEmptyErrorPreservesHttpStatus() throws Exception {
        @SuppressWarnings("unchecked")
        Call<Object> call = mock(Call.class);
        when(call.execute()).thenReturn(errorResponse(404, ""));

        BybitApiException failure = assertThrows(BybitApiException.class,
                () -> BybitApiServiceGenerator.executeSync(call));
        assertEquals(Integer.valueOf(404), failure.getHttpStatusCode());
        assertTrue(failure.getMessage().contains("HTTP 404"));
    }

    @Test
    public void asynchronousMalformedErrorReachesFailureCallbackWithHttpStatus() {
        @SuppressWarnings("unchecked")
        Call<Object> call = mock(Call.class);
        AtomicReference<Throwable> failure = new AtomicReference<>();
        BybitApiCallbackAdapter<Object> adapter = new BybitApiCallbackAdapter<>(new BybitApiCallback<Object>() {
            @Override
            public void onResponse(Object value) {
                fail("Expected the failure callback");
            }

            @Override
            public void onFailure(Throwable cause) {
                failure.set(cause);
            }
        });

        adapter.onResponse(call, errorResponse(502, "<html>Bad gateway</html>"));
        assertTrue(failure.get() instanceof BybitApiException);
        BybitApiException error = (BybitApiException) failure.get();
        assertEquals(Integer.valueOf(502), error.getHttpStatusCode());
        assertNotNull(error.getCause());
    }

    @Test
    public void throwingFailureCallbackIsInvokedOnlyOnce() {
        @SuppressWarnings("unchecked")
        Call<Object> call = mock(Call.class);
        AtomicInteger invocations = new AtomicInteger();
        BybitApiException callbackError = new BybitApiException("Callback failed");
        BybitApiCallbackAdapter<Object> adapter = new BybitApiCallbackAdapter<>(new BybitApiCallback<Object>() {
            @Override
            public void onResponse(Object value) {
                fail("Expected the failure callback");
            }

            @Override
            public void onFailure(Throwable cause) {
                invocations.incrementAndGet();
                throw callbackError;
            }
        });

        assertSame(callbackError, assertThrows(BybitApiException.class,
                () -> adapter.onResponse(call, errorResponse(400, "{\"code\":400,\"msg\":\"Bad request\"}"))));
        assertEquals(1, invocations.get());
    }
}
