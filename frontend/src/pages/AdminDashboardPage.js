import { useEffect, useState } from "react";
import { useSearchParams } from "react-router-dom";
import Inventory from "./Inventory";
import { getCategories, createCategory } from "../services/categoryService";
import { getAllUsers, getAllOrders, updateOrderStatus } from "../services/adminService";

const TABS = ["Inventory", "Categories", "Orders", "Users"];
const STATUSES = ["PENDING", "CONFIRMED", "SHIPPED", "DELIVERED", "CANCELLED"];

export default function AdminDashboardPage() {
  const [params, setParams] = useSearchParams();
  const tab = TABS.find(name => name.toLowerCase() === params.get("section")) || "Inventory";

  return (
    <div className="page admin-page">
      <div className="admin-heading">
        <h1>{tab}</h1>
        <select className="status-select" aria-label="Admin section" value={tab} onChange={e => setParams({ section: e.target.value.toLowerCase() })}>
          {TABS.map(name => <option key={name}>{name}</option>)}
        </select>
      </div>
      {tab === "Inventory" && <Inventory />}
      {tab === "Categories" && <CategoriesTab />}
      {tab === "Orders" && <OrdersTab />}
      {tab === "Users" && <UsersTab />}
    </div>
  );
}

function CategoriesTab() {
  const [categories, setCategories] = useState([]);
  const [form, setForm] = useState({ name: "", description: "" });
  const [error, setError] = useState("");

  const load = () => getCategories().then(setCategories).catch(() => {});
  useEffect(() => { load(); }, []);

  const handleCreate = async (e) => {
    e.preventDefault();
    setError("");
    try {
      await createCategory(form);
      setForm({ name: "", description: "" });
      load();
    } catch (err) {
      setError(err.response?.data?.message || "Could not create category");
    }
  };

  return (
    <div>
      <form onSubmit={handleCreate} className="admin-form">
        <input className="field" placeholder="Name" value={form.name} onChange={(e) => setForm({ ...form, name: e.target.value })} required />
        <input className="field" placeholder="Description" value={form.description} onChange={(e) => setForm({ ...form, description: e.target.value })} />
        <button type="submit" className="btn btn-primary">Add Category</button>
      </form>
      {error && <div className="form-error">{error}</div>}
      <table className="data-table">
        <thead><tr><th>Name</th><th>Description</th></tr></thead>
        <tbody>
          {categories.map((c) => <tr key={c.id}><td>{c.name}</td><td>{c.description}</td></tr>)}
        </tbody>
      </table>
    </div>
  );
}

function OrdersTab() {
  const [orders, setOrders] = useState(null);
  const [revision, setRevision] = useState(0);
  const [loadError, setLoadError] = useState("");
  const [saveError, setSaveError] = useState("");
  const [saving, setSaving] = useState(null);

  useEffect(() => {
    let active = true;
    let loading = false;
    async function refresh() {
      if (loading || document.visibilityState === "hidden") return;
      loading = true;
      try {
        const rows = await getAllOrders();
        if (active) {
          setOrders([...rows].sort((left, right) => right.id - left.id));
          setLoadError("");
        }
      } catch {
        if (active) setLoadError("Could not refresh orders. Use Refresh orders to retry.");
      } finally {
        loading = false;
      }
    }
    refresh();
    const timer = window.setInterval(refresh, 10000);
    document.addEventListener("visibilitychange", refresh);
    return () => {
      active = false;
      window.clearInterval(timer);
      document.removeEventListener("visibilitychange", refresh);
    };
  }, [revision]);

  async function changeStatus(id, status) {
    setSaving(id);
    setSaveError("");
    try {
      await updateOrderStatus(id, status);
      setRevision(value => value + 1);
    } catch {
      setSaveError("Could not update the order status. Try again.");
    } finally {
      setSaving(null);
    }
  }

  return (
    <section aria-label="Order management">
      <button className="btn btn-secondary" onClick={() => setRevision(value => value + 1)}>Refresh orders</button>
      {loadError && <p role="alert">{loadError}</p>}
      {saveError && <p role="alert">{saveError}</p>}
      {!orders && !loadError && <p role="status">Loading orders…</p>}
      {orders?.length === 0 && !loadError && <p>No orders have been placed yet.</p>}
      {orders?.length > 0 && <table className="data-table">
        <thead><tr><th>Order</th><th>Total</th><th>Status</th></tr></thead>
        <tbody>{orders.map(order => <tr key={order.id}>
          <td>#{order.id}</td>
          <td>Rs. {order.totalAmount}</td>
          <td><select className="status-select" aria-label={"Status for order " + order.id}
            disabled={saving !== null} value={order.status} onChange={e => changeStatus(order.id, e.target.value)}>
            {STATUSES.map(status => <option key={status}>{status}</option>)}
          </select></td>
        </tr>)}</tbody>
      </table>}
    </section>
  );
}

function UsersTab() {
  const [users, setUsers] = useState([]);
  useEffect(() => { getAllUsers().then(setUsers).catch(() => {}); }, []);

  return (
    <table className="data-table">
      <thead><tr><th>Name</th><th>Email</th><th>Roles</th></tr></thead>
      <tbody>
        {users.map((u) => (
          <tr key={u.id}><td>{u.fullName}</td><td>{u.email}</td><td>{u.roles.join(", ")}</td></tr>
        ))}
      </tbody>
    </table>
  );
}
