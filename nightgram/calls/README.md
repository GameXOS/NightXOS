# Experimental Telegram call engine
The pinned Telegram X source provides an Android tgcalls/WebRTC build reference. Run `bash nightgram/calls/fetch-call-engine.sh /path/to/new-directory` to obtain its exact source and dependency revisions. This is a source acquisition step, not a working call engine.

Before packaging, review GPL-3.0 obligations for Telegram X glue and all dependency licenses, provide corresponding source and notices as required, and verify ABI builds. Integrate JNI lifecycle, TDLib call state and signaling, runtime microphone/camera permissions, audio routing and video surfaces. Never log call keys or signaling payloads. Keep call controls disabled until native initialization and two-account tests pass. No automatic calls or permission requests are introduced here.
