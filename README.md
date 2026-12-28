<svg width="200" height="200">
  <defs>
    <clipPath id="circle-clip">
      <circle cx="100" cy="100" r="100" />
    </clipPath>
  </defs>
  <image 
    href="app/src/main/res/mipmap-xxxhdpi/ic_launcher.png" 
    width="200" 
    height="200" 
    preserveAspectRatio="xMidYMid slice" 
    clip-path="url(#circle-clip)" 
  />
</svg>

<h1 align="center">armonia</h1>

<p align="center">Music to play, videos to watch, lyrics to follow, and songs to take with you.</p>

<p align="center">
  <a href="#get-armonia">Get armonia</a> ·
  <a href="#what-you-can-do">What you can do</a> ·
  <a href="#screenshots">Screenshots</a> ·
  <a href="#build-from-source">Build from source</a>
</p>

armonia is an Android music app for everyday listening. Play a song, keep your queue close, follow along with lyrics, and switch to video when it’s available. You can also download music to listen to later.

## What you can do

### Press play and settle in

The player keeps the song, playback controls, and queue together, so it’s easy to stay with the music and decide what comes next.

### Follow the lyrics

Bring up lyrics while you listen and follow along as the song plays.

### Watch when there’s a video

Some tracks have a video view too. Switch to it from the player when one is available.

### Keep music for later

Download songs in the app and find them again in Downloads when you want to listen later.

### Play music on your device

armonia can play music already stored on your phone alongside music you find in the app.

## Screenshots

<p align="center">
  <img src="assets/screenshots/ambient-player-compressed.gif" width="32%" alt="armonia's full-screen music player">
  <img src="assets/screenshots/lyrics-focus-compressed.gif" width="32%" alt="The player with a preview of the current lyrics">
  <img src="assets/screenshots/player-lyrics-compressed.gif" width="32%" alt="Lyrics following along with the song">
</p>

## Get armonia

**[Download armonia v3.3.2](https://github.com/sugyan-code/armonia/releases/download/v3.3.2/armonia-v3.3.2.apk)** or visit the [Releases page](https://github.com/sugyan-code/armonia/releases). armonia requires Android 8.0 (API 26) or newer.

On your phone, open the downloaded APK and follow Android’s install prompts. If asked, allow your browser to install apps.

## Build from source

You’ll need Android Studio, the Android SDK, and JDK 17 or newer.

On Windows, run <code>gradlew.bat assembleProdRelease</code>. On macOS or Linux, run <code>./gradlew assembleProdRelease</code>. The APK is written to <code>app/build/outputs/apk/prod/release/</code>.

## License

armonia is licensed under the [GNU General Public License v3.0](LICENSE).

armonia is an independent project and is not affiliated with YouTube, Google, or Spotify.
