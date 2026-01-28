package com.technonext.ridesharing.driverservice.security.grpc;

import com.technonext.ridesharing.driverservice.security.util.SecurityUtils;
import io.grpc.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;

@Log4j2
@RequiredArgsConstructor
public class JwtGrpcClientInterceptor implements ClientInterceptor {

    private final SecurityUtils securityUtils;
    private static final Metadata.Key<String> AUTHORIZATION =
        Metadata.Key.of("Authorization", Metadata.ASCII_STRING_MARSHALLER);

    @Override
    public <ReqT, RespT> ClientCall<ReqT, RespT> interceptCall(
        MethodDescriptor<ReqT, RespT> method,
        CallOptions callOptions,
        Channel next) {

        return new ForwardingClientCall.SimpleForwardingClientCall<ReqT, RespT>(
            next.newCall(method, callOptions)) {

            @Override
            public void start(Listener<RespT> responseListener, Metadata headers) {

                String token = securityUtils.getCurrentAccessToken();
                if (token != null && !token.isBlank()) {
                    log.debug("Injecting JWT access token into outgoing gRPC request");
                    headers.put(AUTHORIZATION, "Bearer " + token);
                } else {
                    log.debug("No JWT token found in SecurityContext. Proceeding without Authorization header.");
                }

                super.start(responseListener, headers);
            }

        };
    }
}