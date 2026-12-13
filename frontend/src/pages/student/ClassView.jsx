import { useEffect, useState } from "react";
import { Link, useParams } from "react-router-dom";
import api, { errorMessage, fileUrl } from "../../api";
import Icon from "../../components/Icon";
import { niceTime } from "../admin/TopicContent";

// Get the video id from a YouTube link, so we can play it inside the page.
// Works for youtube.com/watch?v=ID, youtu.be/ID, youtube.com/shorts/ID, youtube.com/embed/ID
function youtubeId(url) {
  const match = url.match(/(?:v=|youtu\.be\/|shorts\/|embed\/)([\w-]{11})/);
  return match ? match[1] : null;
}

// Student: the inside of a class (topics -> lessons, tutes, zoom classes)
// URL: /student/classes/:classId  (Dulaj's My Classes page links here)
export default function ClassView() {
  const { classId } = useParams();
  const [courseClass, setCourseClass] = useState(null);
  const [topics, setTopics] = useState(null); // null = loading
  const [playing, setPlaying] = useState(null); // id of the lesson that is open
  const [error, setError] = useState("");

  useEffect(() => {
    api.get("/classes/" + classId).then((r) => setCourseClass(r.data));
    // GET /api/classes/{classId}/content -> 403 if the payment is not approved yet
    api
      .get("/classes/" + classId + "/content")
      .then((response) => setTopics(response.data))
      .catch((err) => {
        // 403 here = payment not approved yet -> show the backend's reason
        if (err.response && err.response.status === 403 && err.response.data && err.response.data.message) {
          setError(err.response.data.message);
        } else {
          setError(errorMessage(err));
        }
      });
  }, [classId]);

  // One lesson / tute / zoom row
  function renderItem(item) {
    if (item.type === "LESSON") {
      const videoId = youtubeId(item.videoUrl);
      const open = playing === item.id;
      return (
        <div key={item.id} className="s-item">
          <div className="s-row">
            <div className="type-box blue"><Icon name="play" /></div>
            <div className="content-info">
              <b>{item.title}</b>
              <span className="muted">{item.description || "Video lesson"}</span>
            </div>
            {videoId ? (
              <button className="btn small" onClick={() => setPlaying(open ? null : item.id)}>
                {open ? "Close" : "Watch"}
              </button>
            ) : (
              <a className="btn small" href={item.videoUrl} target="_blank" rel="noreferrer">Watch</a>
            )}
          </div>
          {open && (
            <div className="video-box">
              <iframe
                src={"https://www.youtube.com/embed/" + videoId}
                title={item.title}
                allow="accelerometer; autoplay; encrypted-media; picture-in-picture"
                allowFullScreen
              />
            </div>
          )}
        </div>
      );
    }

    if (item.type === "TUTE") {
      return (
        <div key={item.id} className="s-item">
          <div className="s-row">
            <div className="type-box orange"><Icon name="file" /></div>
            <div className="content-info">
              <b>{item.title}</b>
              <span className="muted">{item.description || item.fileName}</span>
            </div>
            <a className="btn small light" href={fileUrl(item.fileId)} target="_blank" rel="noreferrer">
              Open PDF
            </a>
          </div>
        </div>
      );
    }

    // ZOOM
    return (
      <div key={item.id} className="s-item">
        <div className="s-row">
          <div className="type-box sky"><Icon name="video" /></div>
          <div className="content-info">
            <b>{item.title}</b>
            <span className="muted">Live class · {niceTime(item.zoomTime)}</span>
          </div>
          <a className="btn small zoom" href={item.zoomLink} target="_blank" rel="noreferrer">Join</a>
        </div>
      </div>
    );
  }

  return (
    <div>
      <div className="crumbs">
        <Link to="/student/my-classes">My Classes</Link>
        <Icon name="chevron" size={14} />
        <span>{courseClass ? courseClass.title : "..."}</span>
      </div>

      <div className="page-head">
        <div>
          <h1>{courseClass ? courseClass.title : ""}</h1>
          <p>{courseClass ? courseClass.teacher : ""}</p>
        </div>
      </div>

      {error && (
        <div className="card empty">
          <Icon name="clock" size={40} />
          <h3>You cannot open this class yet</h3>
          <p>{error}</p>
        </div>
      )}

      {!error && topics === null && <p className="muted">Loading...</p>}

      {topics && topics.length === 0 && (
        <div className="card empty">
          <h3>No lessons yet</h3>
          <p>Your teacher will add lessons soon.</p>
        </div>
      )}

      {topics &&
        topics.map((topic) => (
          <div key={topic.id} className="card topic-card">
            <h3>{topic.title}</h3>
            {topic.contents.length === 0 && <p className="muted">Nothing here yet.</p>}
            {topic.contents.map((item) => renderItem(item))}
          </div>
        ))}
    </div>
  );
}
