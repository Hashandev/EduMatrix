import { useEffect, useState } from "react";
import api, { errorMessage } from "../../api";
import Icon from "../../components/Icon";
import Modal from "../../components/Modal";
import StatusPill from "../../components/StatusPill";

// Admin: see, edit and delete users.
// (New students make their own account on the Register page,
//  because only register sets a password.)
export default function Students() {
  const [users, setUsers] = useState([]);
  const [search, setSearch] = useState("");
  const [roleFilter, setRoleFilter] = useState("ALL");
  const [editing, setEditing] = useState(null); // the user in the pop-up, or null
  const [error, setError] = useState("");

  // GET /api/users
  function loadUsers() {
    api
      .get("/users")
      .then((response) => setUsers(response.data))
      .catch((err) => setError(errorMessage(err)));
  }

  useEffect(() => {
    loadUsers();
  }, []);

  // Filter like a Python list comprehension: [u for u in users if ...]
  const shown = users.filter((u) => {
    const text = (u.firstName + " " + u.lastName + " " + u.email).toLowerCase();
    const matchSearch = text.includes(search.toLowerCase());
    const matchRole = roleFilter === "ALL" || u.role === roleFilter;
    return matchSearch && matchRole;
  });

  function handleChange(e) {
    setEditing({ ...editing, [e.target.name]: e.target.value });
  }

  // PUT /api/users/{id}
  async function handleSave(e) {
    e.preventDefault();
    try {
      await api.put("/users/" + editing.id, editing);
      setEditing(null);
      loadUsers();
    } catch (err) {
      setError(errorMessage(err));
    }
  }

  // DELETE /api/users/{id}
  async function handleDelete(user) {
    if (!window.confirm("Delete " + user.firstName + " " + user.lastName + "?")) return;
    try {
      await api.delete("/users/" + user.id);
      loadUsers();
    } catch (err) {
      setError(errorMessage(err));
    }
  }

  return (
    <div>
      <div className="page-head">
        <div>
          <h1>Students</h1>
          <p>{users.length} users</p>
        </div>
      </div>

      {error && <div className="alert error">{error}</div>}

      <div className="card">
        <div className="toolbar">
          <input placeholder="Search name or email..." value={search} onChange={(e) => setSearch(e.target.value)} />
          <select value={roleFilter} onChange={(e) => setRoleFilter(e.target.value)}>
            <option value="ALL">All roles</option>
            <option value="STUDENT">Students</option>
            <option value="ADMIN">Admins</option>
          </select>
        </div>

        <table className="table">
          <thead>
            <tr>
              <th>Name</th>
              <th>Email</th>
              <th>Phone</th>
              <th>Role</th>
              <th></th>
            </tr>
          </thead>
          <tbody>
            {shown.map((u) => (
              <tr key={u.id}>
                <td><b>{u.firstName} {u.lastName}</b></td>
                <td>{u.email}</td>
                <td>{u.phone || "-"}</td>
                <td><StatusPill status={u.role} /></td>
                <td>
                  <div className="actions">
                    <button className="btn light small" onClick={() => setEditing(u)}>
                      <Icon name="edit" size={14} /> Edit
                    </button>
                    <button className="btn danger small" onClick={() => handleDelete(u)}>
                      <Icon name="trash" size={14} /> Delete
                    </button>
                  </div>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
        {shown.length === 0 && <p className="muted" style={{ padding: 12 }}>No users found.</p>}
      </div>

      <Modal open={editing !== null} title="Edit user" onClose={() => setEditing(null)}>
        {editing && (
          <form className="form" onSubmit={handleSave}>
            <div className="form-row">
              <div className="field">
                <label>First name</label>
                <input name="firstName" value={editing.firstName} onChange={handleChange} required />
              </div>
              <div className="field">
                <label>Last name</label>
                <input name="lastName" value={editing.lastName} onChange={handleChange} required />
              </div>
            </div>
            <div className="field">
              <label>Email</label>
              <input type="email" name="email" value={editing.email} onChange={handleChange} required />
            </div>
            <div className="form-row">
              <div className="field">
                <label>Phone</label>
                <input name="phone" value={editing.phone || ""} onChange={handleChange} />
              </div>
              <div className="field">
                <label>Role</label>
                <select name="role" value={editing.role} onChange={handleChange}>
                  <option value="STUDENT">STUDENT</option>
                  <option value="ADMIN">ADMIN</option>
                </select>
              </div>
            </div>
            <div className="field">
              <label>Address</label>
              <input name="address" value={editing.address || ""} onChange={handleChange} />
            </div>
            <div className="form-buttons">
              <button type="button" className="btn light" onClick={() => setEditing(null)}>Cancel</button>
              <button className="btn">Save</button>
            </div>
          </form>
        )}
      </Modal>
    </div>
  );
}
