#!/bin/bash
# Records each demo segment from the emulator, adds the Arabic narration, and joins them.
set -u
cd "$(dirname "$0")/segments"
export ANDROID_SERIAL=emulator-5554
R=~/.maestro-runner/bin/maestro-runner
for i in 1 2 3 4 5 6 7; do
  adb shell rm -f /sdcard/seg$i.mp4
  adb shell screenrecord --bit-rate 6000000 /sdcard/seg$i.mp4 &
  REC=$!
  sleep 1.5
  MAESTRO_RUNNER_NO_TELEMETRY=1 $R --platform android --device $ANDROID_SERIAL test --output /tmp/loyalty-rec s$i.yaml > run$i.log 2>&1
  status=$(grep -cE "Passed: 1" run$i.log)
  sleep 1.5
  adb shell pkill -INT screenrecord; wait $REC 2>/dev/null; sleep 1.5
  adb pull -q /sdcard/seg$i.mp4 seg$i.mp4
  say -v Majed -r 165 -o n$i.aiff -f n$i.txt
  echo "segment $i passed=$status"
done
for i in 1 2 3 4 5 6 7; do
  v=$(ffprobe -v error -show_entries format=duration -of csv=p=0 seg$i.mp4)
  a=$(ffprobe -v error -show_entries format=duration -of csv=p=0 n$i.aiff)
  pad=$(python3 -c "print(max(0.0, $a + 0.8 - $v))")
  ffmpeg -y -loglevel error -i seg$i.mp4 -i n$i.aiff \
    -filter_complex "[0:v]scale=720:-2,fps=30,tpad=stop_mode=clone:stop_duration=$pad,format=yuv420p[v];[1:a]aresample=44100,apad[a]" \
    -map "[v]" -map "[a]" -shortest -c:v libx264 -preset veryfast -crf 23 -c:a aac -b:a 128k out$i.mp4
done
printf "file 'out%s.mp4'\n" 1 2 3 4 5 6 7 > list.txt
ffmpeg -y -loglevel error -f concat -safe 0 -i list.txt -c copy ../video/Loyalty-Demo.mp4
ls -la ../video/Loyalty-Demo.mp4
