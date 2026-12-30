# Call Redirect

An Android app that rewrites outgoing phone numbers using regular expressions
before dialing.

Set Call Redirect as your call-redirection app, then configure a pattern and
replacement. Matching numbers are automatically rewritten, while the dialer and
call log retain the original number.

Requires Android 10 or later.

## Example

Route calls from one number to another phone:

* **Pattern:** `^(?:\+81|0)8012345678$`
* **Replacement:** `+818012345679`

You can also use capture groups to dynamically construct the replacement:

* **Pattern:** `^(?:\+81|0)(\d{10})$`
* **Replacement:** `+81$1`

Tap **Examples** in the app to load built-in presets, or customize
[`examples.json`](app/src/main/assets/examples.json) before building to add
your own.

## Build

On Ubuntu 26.04:

```shell
# Install JVM (>= 17) to run ./gradlew
sudo apt install default-jre-headless

# Create a license-accepted Android SDK root
sudo apt install sdkmanager
export ANDROID_HOME="$HOME/Android/Sdk"
mkdir -p "$ANDROID_HOME"
yes | sdkmanager --licenses

# Build (the JDK the build runs on and the SDK components are downloaded automatically)
./gradlew assembleDebug
```

## License

GPL-3.0-or-later. See [LICENSE](LICENSE).
