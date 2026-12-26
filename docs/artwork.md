# Lumi artwork

The Android [sprite sheet](../app/src/main/assets/lumi.png) is the raster master for motion. The [launcher portrait](../app/src/main/res/drawable-nodpi/lumi.png) is a separate image. Keep their original RGBA data. Use the sheet when exporting previews so fur edges keep partial transparency.

## Howl preview

[howl.png](howl.png) is a looping animated PNG. The six 192 × 208 frames come from the seventh row of the sheet. Their durations follow [Motion.java](../app/src/main/java/io/github/maginazar/lumi/Motion.java) in milliseconds (150, 150, 150, 150, 150, 260).

To regenerate the preview from the repository root with FFmpeg, run the following command.

```sh
ffmpeg -v error -i app/src/main/assets/lumi.png -vf "crop=1152:208:0:1248,untile=6x1,settb=1/100,setpts=N*15" -enc_time_base 1:100 -fps_mode passthrough -plays 0 -final_delay 26/100 -compression_level 9 -pred mixed -f apng docs/howl.png
```

Check all six frames on white and dark gray. The legacy GIF has binary transparency and can show bright specks around the outline. Keep it for existing links only.
