# MH2p Cluster · Q3Team compatibility add-on

**CarPlay maps in the Audi Virtual Cockpit after an overnight stop.** This add-on starts the Beta 6 map daemon on demand and leaves the Q3Team startup script untouched.

[Download the modified JAR](install/ClusterIntegration_Navigation.jar?raw=true) · [Original Beta 6 JAR](rollback/ClusterIntegration_Navigation.jar?raw=true) · [Source](src/) · [Discussion #9](https://github.com/CrEaK/mh2p-cluster/issues/9)

## When to use it

On my Audi, **Smartphone Map** appeared in the cluster menu, but selecting it gave me a black map with the altitude and compass still visible. The factory map worked. Starting the map daemon manually brought the CarPlay map back. This patch handles that last step automatically.

| Tested by @marrakeshn | Configuration |
| --- | --- |
| Car | Audi A6 C8, model year 2019 |
| MMI | MH2p_ER_AUG35_P2873 |
| Patch | Q3Team GEM 3.7 |
| Base | [CrEaK Audi CarPlay Cockpit Beta 6](https://github.com/CrEaK/mh2p-cluster/releases/tag/carplay-cockpit-beta6) |
| Phone | Wireless Apple CarPlay |

**One vehicle tested.** After the car slept overnight, the MMI and cluster started normally, wireless CarPlay reconnected and the map worked with the SD card removed. Waze may still show different colours across the two screens. See [issue #22](https://github.com/CrEaK/mh2p-cluster/issues/22). Android Auto, other firmware and other releases remain untested.

## Install on an existing Beta 6 setup

This package requires the original Audi Beta 6 installation card. It contains no standalone installer. If the unmodified release works for you, keep it.

1. Park the car and ensure stable power throughout the update. Copy the entire working Beta 6 SD card to your computer, including backups and settings. Keep that copy untouched.
2. Verify the original file at the path below against the **rollback** hash in [SHA256SUMS](SHA256SUMS). Stop if the path or hash differs. A different release may use a different interface.
3. Replace **only** this file on the working card with the JAR from [install](install/). Keep the exact filename. The folder name `aa_only` is intentional.

   ```
   Mods/ClusterIntegration/Update/aa_only/ClusterIntegration_Navigation.jar
   ```

4. Follow the [Beta 6 update procedure](https://github.com/CrEaK/mh2p-cluster/tree/carplay-cockpit-beta6). With ignition on, insert the card. Let the installer run. Remove the card when it announces a normal restart and the screen goes black. Keep the card for recovery.
5. Reconnect CarPlay, select **Smartphone Map** in the cluster and start a route. Repeat after the vehicle has slept with the card removed. No manual GEM script is needed.

On macOS, run `shasum -a 256` followed by a space and drag the JAR into Terminal before pressing Return. From the extracted project root, `shasum -a 256 -c SHA256SUMS` checks both supplied files.

## Roll back

Replace the same file on the SD card with your original Beta 6 JAR or the [rollback copy](rollback/). Repeat step 4. This removes the on-demand change and returns to Beta 6, including its previous startup behaviour. For a full uninstall use the [upstream instructions](https://github.com/CrEaK/mh2p-cluster/tree/carplay-cockpit-beta6) and your saved backups. Recovery depends on a functioning MMI update path. An interrupted update can leave the unit unusable.

## How it works

[Make.java](src/Make.java) keeps the original command sender as `mapSendReady` and routes `sendMirrorCommand` through [MapSession.java](src/MapSession.java). With an existing `/tmp/cluster_ctl` endpoint, commands pass through immediately. A start request with no endpoint schedules a background worker. It checks the child process and the PID file before launching `/eso/bin/apps/cluster/cluster daemon`. It waits up to about eight seconds for the endpoint and retains the latest pending command.

If the screen stays black, check `cluster.log` for `MAP1:`. **companion missing** means the expected executable was absent. **timeout** means the endpoint did not appear in time. **endpoint ready** confirms the endpoint appeared, without confirming video delivery. When reporting an issue, include the firmware, patch version and relevant redacted log lines. Remove VINs, phone identifiers and location data.

## Rebuild and verify

Run `sh tools/build.sh` from the project root with OpenJDK 21, zip, unzip and cmp. The script compiles a stub for type checking, replaces it with the real Beta 6 class before transformation and compares both generated classes byte for byte against the tested JAR. On success it writes `build/ClusterIntegration_Navigation.jar`. ZIP metadata may differ. Keep the supplied install file for vehicle testing.

## Credits and rights

| Project | Contribution |
| --- | --- |
| [Q3Team MH2p GEM](https://github.com/nirvananils/Q3Team-MH2p-GEM) | Q3Team developed the GEM environment used for this test, based on LawPaul’s MH2p SD ModKit. Q3Team and the original contributors retain the rights to their work. GEM is installed separately. |
| [fifthBro/mh2p-cluster](https://github.com/fifthBro/mh2p-cluster) | Original cluster integration, including the Java bridge, video daemon and installer. Copyright © 2026 fifthBro and contributors. |
| [CrEaK/mh2p-cluster](https://github.com/CrEaK/mh2p-cluster/tree/carplay-cockpit-beta6) | Audi A6 C8 CarPlay integration and the Beta 6 navigation JAR used as the base for this add-on. See the [full contributor list](https://github.com/CrEaK/mh2p-cluster/blob/carplay-cockpit-beta6/README.md#thanks). |
| [marrakeshn](https://github.com/marrakeshn) | On-demand startup change, build verification and overnight testing on the A6 C8. |

Thanks to [oCLABA](https://github.com/oCLABA) for reporting the issue. This is an independent community add-on. The upstream authors retain their rights to their respective work.

## Licence

The add-on is available under [CC BY-NC-SA 4.0](LICENSE.md). Credit the authors, link the licence, mark your changes and share adaptations under the same terms. Commercial use is excluded. See [NOTICE.md](NOTICE.md) for the scope of the changes and upstream licences.
