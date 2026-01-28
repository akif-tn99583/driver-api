package com.technonext.ridesharing.driverservice.config;

import com.technonext.fleetservice.grpc.FleetServiceGrpc;
import com.technonext.ridesharing.driverservice.config.properties.GrpcClientProperties;
import com.technonext.ridesharing.driverservice.security.grpc.JwtGrpcClientInterceptor;
import com.technonext.ridesharing.driverservice.security.util.SecurityUtils;
import io.grpc.ManagedChannel;
import io.grpc.netty.shaded.io.grpc.netty.NettyChannelBuilder;
import net.devh.boot.grpc.client.channelfactory.GrpcChannelConfigurer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GrpcClientConfig {

    private final GrpcClientProperties grpcClientProperties;

    public GrpcClientConfig(GrpcClientProperties grpcClientProperties) {
        this.grpcClientProperties = grpcClientProperties;
    }

    @Bean
    public JwtGrpcClientInterceptor jwtGrpcClientInterceptor(SecurityUtils securityUtils) {
        return new JwtGrpcClientInterceptor(securityUtils);
    }

    /**
     * Global channel configurer applied to all gRPC client channels
     */
    @Bean
    public GrpcChannelConfigurer grpcChannelConfigurer() {
        return (channelBuilder, name) -> {
            ((NettyChannelBuilder) channelBuilder)
                    .executor(java.util.concurrent.Executors.newFixedThreadPool(10))
                    .keepAliveTime(30, java.util.concurrent.TimeUnit.SECONDS)
                    .keepAliveTimeout(10, java.util.concurrent.TimeUnit.SECONDS)
                    .keepAliveWithoutCalls(true);
        };
    }

    /**
     * Fleet Service gRPC channel bean
     * Only host and port are needed; executor and keep-alive come from grpcChannelConfigurer
     */
    @Bean
    public ManagedChannel fleetServiceChannel() {
        GrpcClientProperties.ClientConfig config = grpcClientProperties.getFleetService();
        return NettyChannelBuilder
                .forAddress(config.getHost(), config.getPort())
                .usePlaintext() // remove in prod if using TLS
                .build();
    }

    /**
     * Fleet Service blocking stub with shared JWT interceptor
     */
    @Bean
    public FleetServiceGrpc.FleetServiceBlockingStub fleetServiceBlockingStub(
            ManagedChannel fleetServiceChannel,
            JwtGrpcClientInterceptor jwtGrpcClientInterceptor
    ) {
        return FleetServiceGrpc.newBlockingStub(fleetServiceChannel)
                .withInterceptors(jwtGrpcClientInterceptor);
    }
}
