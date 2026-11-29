package com.enftc.hrbuzz;

import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.android.gms.wearable.WearableListenerService;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;

/**
 * Receives the coach setup the phone app sends with "Send setup to watch" ({@link WatchLink}),
 * saves it ({@link Coach#applySetupFromPhone}) and answers {@link WatchLink#OK}, or what went
 * wrong for the phone to show. Google Play services only delivers requests from the HR Buzz
 * phone app signed with the same key, on the person's own paired phone.
 */
public class CoachSetupReceiver extends WearableListenerService {

    @Override
    public Task<byte[]> onRequest(String nodeId, String path, byte[] request) {
        String answer;
        if (!WatchLink.SETUP_PATH.equals(path)) {
            answer = "the watch does not know this request";
        } else {
            String error = Coach.get(this).applySetupFromPhone(request);
            Arrays.fill(request, (byte) 0);
            if (error == null) {
                CoachJob.postSetUp(this);
                answer = WatchLink.OK;
            } else {
                answer = error;
            }
        }
        return Tasks.forResult(answer.getBytes(StandardCharsets.UTF_8));
    }
}
