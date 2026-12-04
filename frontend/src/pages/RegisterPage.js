import { useState } from "react";
import { useNavigate, Link } from "react-router-dom";
import { useAuth } from "../context/AuthContext";

export default function RegisterPage() {
  const [form, setForm] = useState({ fullName: "", email: "", password: "" });
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);
  const { register } = useAuth();
  const navigate = useNavigate();

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError("");
    setLoading(true);
    try {
      await register(form);
      navigate("/");
    } catch (err) {
      const details = err.response?.data;
      const fieldError = [details?.fullName, details?.email, details?.password, details?.passwordWithinByteLimit]
        .find((message) => typeof message === "string");
      setError(details?.message || fieldError || "Registration failed");
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="page page-narrow">
      <h1>Create your account</h1>
      <p className="eyebrow">Join Shopnest to start shopping.</p>

      <div className="form-card">
        {error && <div className="form-error">{error}</div>}
        <form onSubmit={handleSubmit}>
          <div className="field-group">
            <label className="field-label">Full name</label>
            <input
              className="field"
              value={form.fullName}
              onChange={(e) => setForm({ ...form, fullName: e.target.value })}
              required
            />
          </div>
          <div className="field-group">
            <label className="field-label">Email</label>
            <input
              className="field"
              type="email"
              value={form.email}
              onChange={(e) => setForm({ ...form, email: e.target.value })}
              required
            />
          </div>
          <div className="field-group">
            <label className="field-label">Password</label>
            <input
              className="field"
              type="password"
              minLength={12}
              maxLength={72}
              placeholder="At least 12 characters"
              value={form.password}
              onChange={(e) => setForm({ ...form, password: e.target.value })}
              required
            />
          </div>
          <button type="submit" disabled={loading} className="btn btn-primary btn-block">
            {loading ? <span className="spinner" /> : "Register"}
          </button>
        </form>
      </div>

      <p style={{ marginTop: "1rem" }}>Already have an account? <Link to="/login">Login</Link></p>
    </div>
  );
}
