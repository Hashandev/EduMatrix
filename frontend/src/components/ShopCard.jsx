import { fileUrl } from "../api";
import { money } from "../money";

// One card on the Buy Class and Study Packs pages:
// big picture on top, title, price on the right, text, then the buttons
// (the page sends its own buttons as "children")
export default function ShopCard({ imageId, fallback, title, price, text, children }) {
  return (
    <div className="shop-card">
      {imageId ? (
        <img className="shop-img" src={fileUrl(imageId)} alt="" />
      ) : (
        <div className="shop-img shop-img-empty">{fallback}</div>
      )}
      <div className="shop-body">
        <div className="shop-title-row">
          <h3>{title}</h3>
          <div className="shop-price">
            <small>LKR</small>
            <b>{money(price)}</b>
          </div>
        </div>
        <p className="muted">{text}</p>
        <div className="shop-buttons">{children}</div>
      </div>
    </div>
  );
}
