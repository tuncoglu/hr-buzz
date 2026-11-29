package com.enftc.hrbuzz;

import android.content.Context;

import com.google.android.gms.wearable.CapabilityClient;
import com.google.android.gms.wearable.Node;
import com.google.android.gms.wearable.Wearable;

import java.nio.charset.StandardCharsets;

/**
 * {@link WatchLink.Sender} over Google's Wearable Data Layer. Only this Gradle build has it;
 * {@link WatchLink} finds it by name. The Data Layer only reaches the watch app with the same
 * package name and signing key, on the person's own paired watch.
 */
public final class WearSender implements WatchLink.Sender {

    @Override
    public void findWatch(Context c, WatchLink.Done<WatchLink.Watch> done) {
        Wearable.getCapabilityClient(c)
                .getCapability(WatchLink.CAPABILITY, CapabilityClient.FILTER_REACHABLE)
                .addOnSuccessListener(info -> {
                    Node best = null;
                    for (Node n : info.getNodes()) {
                        if (best == null || (n.isNearby() && !best.isNearby())) {
                            best = n;
                        }
                    }
                    if (best == null) {
                        done.done(null, "no watch with HR Buzz is connected");
                    } else {
                        done.done(new WatchLink.Watch(best.getId(), best.getDisplayName()), null);
                    }
                })
                .addOnFailureListener(e -> done.done(null, "Wear OS is not set up on this phone"));
    }

    @Override
    public void send(Context c, WatchLink.Watch to, byte[] data, WatchLink.Done<String> done) {
        Wearable.getMessageClient(c).sendRequest(to.id, WatchLink.SETUP_PATH, data)
                .addOnSuccessListener(answer ->
                        done.done(new String(answer, StandardCharsets.UTF_8), null))
                .addOnFailureListener(e -> done.done(null, "the watch did not answer. Is it "
                        + "connected, with HR Buzz updated?"));
    }
}
