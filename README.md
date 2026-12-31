# Headpat a Friend! (Unofficial) for Fabric 1.20.1

With an empty main hand, stand within 1.5 blocks of a friend and hold right-click on their head. Release the button to stop. This port keeps the hand animation, head tilt, camera sway and optional cat purr.

Install Fabric API and Cardinal Components API (5.2.2 tested) with Fabric Loader 0.16.14. Install the mod on the server and both clients for shared animation. A client can also animate the gesture locally on a server without the mod. The separate Paper plugin has not been tested.

Edit config/headpats.json or use Mod Menu and YACL 3. The default firstPersonSwayStrength is 1 and pettedPlayersPurr is false. This port uses built-in JSON handling instead of Cicada.

Build with Gradle 8.14.3 and Java 21 using `gradle clean build`. The remapped JAR targets Java 17. Server tests with simulated players covered start/stop, concurrent interactions, distance, held items, sync buffer round trips and animation transitions. Client mixin targets loaded headlessly. Real multiplayer sessions, visuals, sounds and optional menus remain unverified.

Based on [Headpat a Friend! by enjarai](https://codeberg.org/enjarai/headpats/src/commit/4d9e27760d22031dc784aed87974d1f752e918b0), MIT. This independent backport was developed with AI assistance.
