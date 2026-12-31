cd ~/src/ff/ffmpeg-7.1.1 || exit 1
TC=~/src/rusty_v8/third_party/android_ndk/toolchains/llvm/prebuilt/linux-x86_64/bin
./configure --target-os=android --arch=aarch64 --enable-cross-compile --cc=$TC/aarch64-linux-android26-clang --cxx=$TC/aarch64-linux-android26-clang++ --ar=$TC/llvm-ar --nm=$TC/llvm-nm --ranlib=$TC/llvm-ranlib --strip=$TC/llvm-strip \
 --extra-cflags="-I$HOME/src/ff/out/include" --extra-ldflags="-L$HOME/src/ff/out/lib -Wl,-z,max-page-size=16384 -Wl,--gc-sections" \
 --enable-small --enable-static --disable-shared --enable-pic --disable-debug --disable-doc --disable-ffplay --disable-avdevice --disable-postproc --disable-autodetect --enable-zlib --enable-libmp3lame \
 --disable-encoders --enable-encoder=libmp3lame,aac,flac,alac,pcm_s16le,srt,subrip,webvtt,ass,ssa,mov_text,mjpeg,png \
 --disable-decoders --enable-decoder=aac,aac_latm,mp3,mp3float,mp2,opus,vorbis,flac,alac,ac3,eac3,amrnb,amrwb,wmav2,pcm_s16le,pcm_s16be,pcm_s24le,pcm_f32le,pcm_mulaw,pcm_alaw,h264,hevc,vp8,vp9,mpeg4,h263,mjpeg,png,webp,srt,subrip,webvtt,ass,ssa,mov_text \
 --disable-filters --enable-filter=aresample,aformat,anull,null,format,scale,atrim,trim,volume,copy,acopy,setpts,asetpts \
 --disable-hwaccels --disable-indevs --disable-outdevs --disable-network > /tmp/ffconf.log 2>&1 || { tail -5 /tmp/ffconf.log; exit 1; }
make -j4 ffmpeg ffprobe > /tmp/ffmake.log 2>&1; echo EXIT $?; ls -la ffmpeg ffprobe
