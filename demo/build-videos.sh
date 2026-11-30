#!/bin/bash
# Builds two videos from the recorded segments: one with Arabic voice, one silent with on-screen captions.
set -eu
cd "$(dirname "$0")/segments"
trim() { # start of motion, minus a short lead-in
  local e; e=$(ffmpeg -hide_banner -i "$1" -vf "freezedetect=n=0.002:d=1.5" -map 0:v -f null - 2>&1 | grep -m1 freeze_end | grep -oE "[0-9.]+$" || true)
  local d; d=$(ffprobe -v error -show_entries format=duration -of csv=p=0 "$1")
  python3 -c "print(max(0.0, min(float('${e:-0}') + 0.4, $d - 2.0)))"
}
for i in 1 2 3 4 5 6 7; do
  ss=$(trim seg$i.mp4)
  # segment 1 starts with the previous run's screen until the app shows the login screen at about 20 s
  [ "$i" = 1 ] && ss=19.8
  ffmpeg -y -loglevel error -ss "$ss" -i seg$i.mp4 -vf "scale=720:-2,fps=30,format=yuv420p" -an -c:v libx264 -preset veryfast -crf 22 cut$i.mp4
  v=$(ffprobe -v error -show_entries format=duration -of csv=p=0 cut$i.mp4)
  a=$(ffprobe -v error -show_entries format=duration -of csv=p=0 n$i.aiff)
  pad=$(python3 -c "print(max(0.0, $a + 0.8 - $v))")
  # voice version
  ffmpeg -y -loglevel error -i cut$i.mp4 -i n$i.aiff \
    -filter_complex "[0:v]tpad=stop_mode=clone:stop_duration=$pad[v];[1:a]aresample=44100,apad[a]" \
    -map "[v]" -map "[a]" -shortest -c:v libx264 -preset veryfast -crf 22 -c:a aac -b:a 128k voice$i.mp4
  # caption version: same length, silent track kept so the parts join cleanly
  swift ../caption.swift n$i.txt cap$i.png
  ffmpeg -y -loglevel error -i cut$i.mp4 -loop 1 -i cap$i.png -f lavfi -i anullsrc=r=44100:cl=stereo \
    -filter_complex "[0:v]tpad=stop_mode=clone:stop_duration=$pad[b];[b][1:v]overlay=0:H-h-70:shortest=1[v]" \
    -map "[v]" -map 2:a -shortest -c:v libx264 -preset veryfast -crf 22 -c:a aac -b:a 64k caption$i.mp4
done
printf "file 'voice%s.mp4'\n" 1 2 3 4 5 6 7 > voice.txt
printf "file 'caption%s.mp4'\n" 1 2 3 4 5 6 7 > caption.txt
ffmpeg -y -loglevel error -f concat -safe 0 -i voice.txt -c copy ../video/Loyalty-Demo-Voice.mp4
ffmpeg -y -loglevel error -f concat -safe 0 -i caption.txt -c copy ../video/Loyalty-Demo-Captions.mp4
rm -f ../video/Loyalty-Demo.mp4
for f in ../video/*.mp4; do printf "%s %.0fs %s\n" "$(basename "$f")" "$(ffprobe -v error -show_entries format=duration -of csv=p=0 "$f")" "$(du -h "$f" | cut -f1)"; done
