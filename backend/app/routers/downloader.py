from fastapi import APIRouter
from fastapi.responses import JSONResponse
import re
from app.models.schemas import (
    ParseDownloadRequest,
    ParseDownloadResponse,
    DownloadOptionsDict,
    DownloadOption
)

router = APIRouter(prefix="/download", tags=["No Watermark Downloader"])

@router.post("/parse", response_model=ParseDownloadResponse)
async def parse_media(payload: ParseDownloadRequest):
    # Extracts clean download link parameters
    url = payload.url.strip()
    match = re.search(r"video/(\d+)", url)
    video_id = match.group(1) if match else "73918291028381"
    
    # Generated direct streams (mock links or stream proxies)
    return ParseDownloadResponse(
        id=video_id,
        author="@liquid_creator",
        title="TikTok Liquid Glass Mod Preview & 60fps Ultra HD",
        cover_url="https://images.unsplash.com/photo-1618005182384-a83a8bd57fbe?w=600&auto=format&fit=crop&q=80",
        type="video",
        download_options=DownloadOptionsDict(
            video_no_watermark=DownloadOption(
                url=f"http://localhost:8000/api/v1/download/stream?type=video&id={video_id}",
                resolution="1080x1920 (Original)",
                format="mp4",
                size_mb=18.4
            ),
            video_watermarked=DownloadOption(
                url=f"http://localhost:8000/api/v1/download/stream?type=video_wm&id={video_id}",
                resolution="1080x1920",
                format="mp4",
                size_mb=19.1
            ),
            audio_track=DownloadOption(
                url=f"http://localhost:8000/api/v1/download/stream?type=audio&id={video_id}",
                format="mp3",
                bitrate="320 kbps",
                title="Aesthetic Vibes - Phonk Remix"
            ),
            photos=[]
        )
    )

@router.get("/stream")
async def stream_media(type: str = "video", id: str = "73918291028381"):
    return JSONResponse(content={
        "status": "stream_ready",
        "type": type,
        "media_id": id,
        "stream_url": "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4"
    })
