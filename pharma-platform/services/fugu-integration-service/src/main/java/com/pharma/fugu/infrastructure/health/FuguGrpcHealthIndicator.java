package com.pharma.fugu.infrastructure.health;

import net.devh.boot.grpc.client.inject.GrpcClient;
import io.grpc.ConnectivityState;
import io.grpc.ManagedChannel;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;

@Component("fuguGrpcHealthIndicator")
public class FuguGrpcHealthIndicator implements HealthIndicator {

    @GrpcClient("fugu")
    private io.grpc.Channel channel;

    @Override
    public Health health() {
        if (channel instanceof ManagedChannel managedChannel) {
            ConnectivityState state = managedChannel.getState(true);
            if (state == ConnectivityState.READY || state == ConnectivityState.IDLE) {
                return Health.up().withDetail("gRPC Connectivity State", state).build();
            } else {
                return Health.down().withDetail("gRPC Connectivity State", state).build();
            }
        }
        return Health.unknown().withDetail("channel", "Not a ManagedChannel").build();
    }
}
