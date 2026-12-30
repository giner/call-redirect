package giner.callredirect;

import android.content.SharedPreferences;
import android.net.Uri;
import android.telecom.CallRedirectionService;
import android.telecom.PhoneAccountHandle;

import java.util.regex.Pattern;

public class RedirectService extends CallRedirectionService {

    @Override
    public void onPlaceCall(Uri handle, PhoneAccountHandle initialPhoneAccount, boolean allowInteractiveResponse) {
        SharedPreferences prefs = getSharedPreferences("prefs", MODE_PRIVATE);
        String original = handle.getSchemeSpecificPart();
        String redirected = original;
        String action = "disabled";
        if (prefs.getBoolean("enabled", true)) {
            action = "skipped";
            try {
                String pattern = prefs.getString("pattern", "");
                if ("tel".equals(handle.getScheme()) && !pattern.isEmpty()) {
                    redirected = Pattern.compile(pattern).matcher(original)
                            .replaceFirst(prefs.getString("replacement", ""));
                    action = !redirected.equals(original) && !redirected.trim().isEmpty()
                            ? "redirected" : "unmodified";
                }
            } catch (RuntimeException e) {
                action = "bad regex: " + e.getMessage();
            }
        }
        prefs.edit()
                .putString("lastFrom", original)
                .putString("lastTo", redirected)
                .putString("lastAction", action)
                .putLong("lastAt", System.currentTimeMillis())
                .apply();
        if ("redirected".equals(action)) {
            redirectCall(Uri.fromParts("tel", redirected, null), initialPhoneAccount, false);
        } else {
            placeCallUnmodified();
        }
    }
}
