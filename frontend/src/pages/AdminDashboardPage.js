import { useEffect, useState } from "react";
import { getProducts, createProduct, deleteProduct } from "../services/productService";
import { getCategories, createCategory } from "../services/categoryService";
import { getAllUsers, getAllOrders, updateOrderStatus } from "../services/adminService";

const TABS = ["Products", "Categories", "Orders", "Users"];
const STATUSES = ["PENDING", "CONFIRMED", "SHIPPED", "DELIVERED", "CANCELLED"];

export default function AdminDashboardPage() {
  const [tab, setTab] = useState("Products");

  return (
    <div className="page">
      <h1>Admin Dashboard</h1>
      <div className="admin-tabs">
        {TABS.map((t) => (
          <button
            key={t}
            className={`admin-tab ${tab === t ? "active" : ""}`}
            onClick={() => setTab(t)}
          >
            {t}
          </button>
        ))}
      </div>

      {tab === "Products" && <ProductsTab />}
      {tab === "Categories" && <CategoriesTab />}
      {tab === "Orders" && <OrdersTab />}
      {tab === "Users" && <UsersTab />}
    </div>
  );
}

function ProductsTab() {
  const [products, setProducts] = useState([]);
  const [categories, setCategories] = useState([]);
  const [form, setForm] = useState({ name: "", description: "", price: "", stockQuantity: "", categoryId: "" });
  const [error, setError] = useState("");

  const load = () => {
    getProducts({ size: 100 }).then((data) => setProducts(data.content)).catch(() => {});
    getCategories().then(setCategories).catch(() => {});
  };

  useEffect(load, []);

  const handleCreate = async (e) => {
    e.preventDefault();
    setError("");
    try {
      await createProduct({ ...form, price: Number(form.price), stockQuantity: Number(form.stockQuantity), categoryId: Number(form.categoryId) });
      setForm({ name: "", description: "", price: "", stockQuantity: "", categoryId: "" });
      load();
    } catch (err) {
      setError(err.response?.data?.message || "Could not create product");
    }
  };

  const handleDelete = async (id) => {
    await deleteProduct(id);
    load();
  };

  return (
    <div>
      <form onSubmit={handleCreate} className="admin-form">
        <input className="field" placeholder="Name" value={form.name} onChange={(e) => setForm({ ...form, name: e.target.value })} required />
        <input className="field" placeholder="Description" value={form.description} onChange={(e) => setForm({ ...form, description: e.target.value })} />
        <input className="field" placeholder="Price" type="number" value={form.price} onChange={(e) => setForm({ ...form, price: e.target.value })} required />
        <input className="field" placeholder="Stock" type="number" value={form.stockQuantity} onChange={(e) => setForm({ ...form, stockQuantity: e.target.value })} required />
        <select className="field" value={form.categoryId} onChange={(e) => setForm({ ...form, categoryId: e.target.value })} required>
          <option value="">Category</option>
          {categories.map((c) => <option key={c.id} value={c.id}>{c.name}</option>)}
        </select>
        <button type="submit" className="btn btn-primary">Add Product</button>
      </form>
      {error && <div className="form-error">{error}</div>}

      <table className="data-table">
        <thead>
          <tr><th>Name</th><th>Category</th><th>Price</th><th>Stock</th><th></th></tr>
        </thead>
        <tbody>
          {products.map((p) => (
            <tr key={p.id}>
              <td>{p.name}</td><td>{p.categoryName}</td><td>Rs. {p.price}</td><td>{p.stockQuantity}</td>
              <td><button className="btn btn-danger btn-sm" onClick={() => handleDelete(p.id)}>Delete</button></td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}

function CategoriesTab() {
  const [categories, setCategories] = useState([]);
  const [form, setForm] = useState({ name: "", description: "" });
  const [error, setError] = useState("");

  const load = () => getCategories().then(setCategories).catch(() => {});
  useEffect(load, []);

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
  const [orders, setOrders] = useState([]);

  const load = () => getAllOrders().then(setOrders).catch(() => {});
  useEffect(load, []);

  const handleStatusChange = async (orderId, status) => {
    await updateOrderStatus(orderId, status);
    load();
  };

  return (
    <table className="data-table">
      <thead><tr><th>Order</th><th>Total</th><th>Status</th></tr></thead>
      <tbody>
        {orders.map((o) => (
          <tr key={o.id}>
            <td>#{o.id}</td>
            <td>Rs. {o.totalAmount}</td>
            <td>
              <select className="status-select" value={o.status} onChange={(e) => handleStatusChange(o.id, e.target.value)}>
                {STATUSES.map((s) => <option key={s} value={s}>{s}</option>)}
              </select>
            </td>
          </tr>
        ))}
      </tbody>
    </table>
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
