# EduMatrix Frontend (React + Vite)

## Run it

1. Start the backend first (port 8080).
2. Then:

```bash
cd frontend
npm install      # only the first time
npm run dev
```

3. Open http://localhost:5173

## Folders

```
src/
├── main.jsx            start point
├── App.jsx             all the URLs (routes)
├── api.js              axios: adds the JWT token to every request
├── auth.js             save / read / remove the login (localStorage)
├── index.css           all styles
├── layouts/
│   ├── StudentLayout.jsx   student sidebar + "Good Morning" top bar
│   └── AdminLayout.jsx     admin grouped sidebar + top bar
├── components/         Icon, Modal, StatusPill, ProtectedRoute, ComingSoon
└── pages/
    ├── Login.jsx, Register.jsx
    ├── student/        student pages
    └── admin/          admin pages
```

## Who builds what

| Member | Student pages | Admin pages |
|---|---|---|
| Hashan | Login, Register, My Profile, AI PDF Q&A | Students, Classes, Enrollments, Results |
| Dulaj | My Classes, My Performance, Buy Class, Study Packs, Tracking and Delivery | Study Packs, Deliveries |
| Rajapaksha | Payment History, Help, Bank Details | Payments, Bank Details, Help Tickets |
| Gunasekara | Dashboard | Dashboard, Announcements |

## How to add your page (team)

1. `git pull` on main, then make your branch: `git checkout -b feature/ui-<your-part>`
2. Make your file, e.g. `src/pages/admin/Payments.jsx`
   (copy `src/pages/admin/Classes.jsx` as a starting example).
3. In `src/App.jsx`, import your page and replace its `<ComingSoon ... />` line:

```jsx
import Payments from "./pages/admin/Payments";
...
<Route path="payments" element={<Payments />} />
```

4. Call the backend with `api`:

```jsx
import api, { errorMessage } from "../../api";

api.get("/payments")               // GET  http://localhost:8080/api/payments
api.put("/payments/" + id + "/approve")
```

The token is added for you. Do not add `Authorization` headers yourself.

5. Push your branch and open a Pull Request.

## Rules

- Only edit your own page files and your own lines in `App.jsx`.
- Need a change in `api.js`, `auth.js`, a layout or `index.css`? Ask Hashan first.
- Use the same CSS classes (`card`, `table`, `btn`, `pill`, `form`, `field`) so all pages look the same.
- Never push `node_modules/` (it is in `.gitignore`).

## Classes, topics and content (Hashan)

Admin: **Classes → Content → Topic → Lessons & content**

| Page | URL | API |
|---|---|---|
| Classes (image, status) | `/admin/classes` | `GET /api/classes/all`, `POST/PUT/DELETE /api/classes` |
| Topics of a class | `/admin/classes/:classId` | `GET/POST /api/classes/{id}/topics`, `PUT/DELETE /api/topics/{id}` |
| Lessons / tutes / zoom of a topic | `/admin/classes/:classId/topics/:topicId` | `GET/POST /api/topics/{id}/contents`, `PUT/DELETE /api/contents/{id}` |
| Student class page | `/student/classes/:classId` | `GET /api/classes/{id}/content` (only if enrollment is ACTIVE) |

Files: upload with `uploadFile(file)` from `api.js`, show with `fileUrl(id)`.

### For Dulaj
- **Buy Class:** use `GET /api/classes`. It returns only PUBLISHED classes, so every new class the admin makes shows here.
  Show the picture with `<img src={fileUrl(c.imageId)} />` (only if `c.imageId` is not empty).
- **My Classes:** for an ACTIVE class, add a button: `<Link to={"/student/classes/" + e.classId}>Open</Link>`.
- **Study Packs:** `GET /api/study-packs` already returns every pack, so new packs show at once.
