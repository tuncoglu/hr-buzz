package com.enftc.hrbuzz;

import android.content.Context;

/**
 * The phone app's link to the HR Buzz watch app, used to send the coach setup (key included)
 * from the phone to the watch in one tap. It travels over Google's Wearable Data Layer, which
 * only connects apps with this package name and signing key on the person's own paired
 * devices, encrypted over the watch's Bluetooth link.
 *
 * The Data Layer needs Google Play services, which only the Gradle builds carry (the phone's
 * ondevice/ build has {@code WearSender}, the watch's wear-gradle/ build the receiver). Like
 * {@link OnDevice}, the class is found by name, so the builds without it (../build.sh,
 * build-wear.sh) compile and simply show no "Send to watch" button.
 */
public final class WatchLink {

    /** What the watch app advertises (wear-gradle/app/src/main/res/values/wear.xml). */
    public static final String CAPABILITY = "hrbuzz_watch";
    /** The request path for the coach setup. */
    public static final String SETUP_PATH = "/hrbuzz/coach-setup";
    /** What the watch answers when the setup was saved; anything else is an error message. */
    public static final String OK = "ok";

    /** Called once, on the main thread: a value, or null and the reason. */
    public interface Done<T> {
        void done(T value, String error);
    }

    /** A watch the setup can go to. */
    public static final class Watch {
        public final String id;
        public final String name;

        public Watch(String id, String name) {
            this.id = id;
            this.name = name;
        }
    }

    /** Implemented by WearSender in the phone's Gradle build. */
    public interface Sender {
        /** The connected watch that has HR Buzz on it, or null (and why) when there is none. */
        void findWatch(Context c, Done<Watch> done);

        /** Sends the bytes to the watch and passes on its answer ({@link #OK} or an error). */
        void send(Context c, Watch to, byte[] data, Done<String> done);
    }

    private static final String SENDER_CLASS = "com.enftc.hrbuzz.WearSender";
    private static Sender sender;
    private static boolean looked;

    private WatchLink() {
    }

    /** The sender, or null when this build has no Data Layer. */
    public static synchronized Sender sender() {
        if (!looked) {
            looked = true;
            try {
                sender = (Sender) Class.forName(SENDER_CLASS).getDeclaredConstructor()
                        .newInstance();
            } catch (ReflectiveOperationException | LinkageError | ClassCastException e) {
                sender = null;
            }
        }
        return sender;
    }
}
