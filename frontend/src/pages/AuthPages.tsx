import React, { useEffect, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { Shield, Lock, UserPlus, KeyRound } from 'lucide-react';
import api from '../api/client';
import { useAuth } from '../context/AuthContext';

export const LoginPage: React.FC = () => {
  const { login } = useAuth();
  const navigate = useNavigate();
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);
  const [adminInitialized, setAdminInitialized] = useState(true);

  useEffect(() => {
    api.get('/auth/bootstrap-status').then((r) => setAdminInitialized(r.data.adminInitialized)).catch(() => {});
  }, []);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError('');
    setLoading(true);
    try {
      const user = await login(email, password);
      navigate(user.roles.includes('ROLE_ADMIN') ? '/admin' : '/customer');
    } catch (err: any) {
      setError(err.response?.data?.message || 'Invalid credentials');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="min-h-[82vh] flex items-center justify-center px-4 py-16 bg-sand/50">
      <div className="w-full max-w-md luxury-card p-8 sm:p-10">
        <div className="w-12 h-12 rounded-xl bg-charcoal text-gold flex items-center justify-center mb-5">
          <Lock className="w-6 h-6" />
        </div>
        <h1 className="font-serif text-3xl font-semibold">Portal Sign In</h1>
        <p className="text-sm text-stone-500 mt-1">Access your SB Constructions Customer or Administrator Portal</p>

        {!adminInitialized && (
          <div className="mt-4 rounded-xl bg-amber-50 border border-amber-300 p-3.5 text-xs text-amber-900">
            First-time deployment detected: No administrator exists yet.{' '}
            <Link to="/admin/setup" className="font-bold underline">Complete one-time Admin Setup →</Link>
          </div>
        )}

        {error && <div className="mt-4 rounded-lg bg-red-50 border border-red-200 p-3 text-xs text-red-700">{error}</div>}

        <form onSubmit={handleSubmit} className="mt-6 space-y-4">
          <div>
            <label className="block text-xs font-semibold uppercase tracking-wider text-stone-600 mb-1">Email</label>
            <input className="input-field" type="email" required value={email} onChange={(e) => setEmail(e.target.value)} />
          </div>
          <div>
            <label className="block text-xs font-semibold uppercase tracking-wider text-stone-600 mb-1">Password</label>
            <input className="input-field" type="password" required value={password} onChange={(e) => setPassword(e.target.value)} />
          </div>
          <button type="submit" disabled={loading} className="btn-gold w-full">
            {loading ? 'Authenticating...' : 'Sign In Securely'}
          </button>
        </form>

        <div className="mt-6 flex items-center justify-between text-xs text-stone-500">
          <Link to="/forgot-password" className="hover:text-gold-dark">Forgot password?</Link>
          <Link to="/register" className="font-semibold text-charcoal hover:text-gold-dark">New Customer? Register</Link>
        </div>
      </div>
    </div>
  );
};

export const RegisterPage: React.FC = () => {
  const { register } = useAuth();
  const navigate = useNavigate();
  const [form, setForm] = useState({ fullName: '', email: '', phone: '', password: '', city: '', address: '' });
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError('');
    setLoading(true);
    try {
      await register(form);
      navigate('/customer');
    } catch (err: any) {
      setError(err.response?.data?.message || 'Registration failed');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="min-h-[82vh] flex items-center justify-center px-4 py-16 bg-sand/50">
      <div className="w-full max-w-lg luxury-card p-8 sm:p-10">
        <div className="w-12 h-12 rounded-xl bg-charcoal text-gold flex items-center justify-center mb-5">
          <UserPlus className="w-6 h-6" />
        </div>
        <h1 className="font-serif text-3xl font-semibold">Customer Registration</h1>
        <p className="text-sm text-stone-500 mt-1">Track your construction milestones, architectural designs, quotations, and payments.</p>

        {error && <div className="mt-4 rounded-lg bg-red-50 border border-red-200 p-3 text-xs text-red-700">{error}</div>}

        <form onSubmit={handleSubmit} className="mt-6 space-y-4">
          <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
            <div>
              <label className="block text-xs font-semibold uppercase text-stone-600 mb-1">Full Name *</label>
              <input className="input-field" required value={form.fullName} onChange={(e) => setForm({ ...form, fullName: e.target.value })} />
            </div>
            <div>
              <label className="block text-xs font-semibold uppercase text-stone-600 mb-1">Phone *</label>
              <input className="input-field" required value={form.phone} onChange={(e) => setForm({ ...form, phone: e.target.value })} />
            </div>
          </div>
          <div>
            <label className="block text-xs font-semibold uppercase text-stone-600 mb-1">Email *</label>
            <input className="input-field" type="email" required value={form.email} onChange={(e) => setForm({ ...form, email: e.target.value })} />
          </div>
          <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
            <div>
              <label className="block text-xs font-semibold uppercase text-stone-600 mb-1">Password (min 8 chars) *</label>
              <input className="input-field" type="password" minLength={8} required value={form.password} onChange={(e) => setForm({ ...form, password: e.target.value })} />
            </div>
            <div>
              <label className="block text-xs font-semibold uppercase text-stone-600 mb-1">City</label>
              <input className="input-field" value={form.city} onChange={(e) => setForm({ ...form, city: e.target.value })} />
            </div>
          </div>
          <button type="submit" disabled={loading} className="btn-gold w-full">
            {loading ? 'Creating Account...' : 'Create Customer Account'}
          </button>
        </form>
        <p className="mt-5 text-xs text-center text-stone-500">
          Already registered? <Link to="/login" className="font-semibold text-charcoal hover:text-gold-dark">Sign In</Link>
        </p>
      </div>
    </div>
  );
};

export const AdminSetupPage: React.FC = () => {
  const { bootstrapAdmin } = useAuth();
  const navigate = useNavigate();
  const [form, setForm] = useState({ fullName: '', email: '', password: '' });
  const [alreadyInitialized, setAlreadyInitialized] = useState(false);
  const [error, setError] = useState('');

  useEffect(() => {
    api.get('/auth/bootstrap-status').then((r) => setAlreadyInitialized(r.data.adminInitialized)).catch(() => {});
  }, []);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError('');
    try {
      await bootstrapAdmin(form);
      navigate('/admin');
    } catch (err: any) {
      setError(err.response?.data?.message || 'Admin bootstrap failed');
    }
  };

  return (
    <div className="min-h-[82vh] flex items-center justify-center px-4 py-16 bg-charcoal text-white">
      <div className="w-full max-w-md bg-obsidian border border-gold/30 rounded-2xl p-8">
        <div className="w-12 h-12 rounded-xl bg-gold/20 text-gold flex items-center justify-center mb-4">
          <Shield className="w-6 h-6" />
        </div>
        <h1 className="font-serif text-3xl font-semibold text-white">One-Time Admin Setup</h1>
        <p className="text-xs text-stone-400 mt-1">
          Initialize the primary SB Constructions administrator account. This endpoint permanently locks once created.
        </p>

        {alreadyInitialized ? (
          <div className="mt-6 rounded-xl bg-white/5 border border-white/10 p-4 text-sm text-stone-300">
            An administrator account is already initialized. Please <Link to="/login" className="text-gold underline">sign in here</Link>.
          </div>
        ) : (
          <form onSubmit={handleSubmit} className="mt-6 space-y-4">
            {error && <div className="rounded-lg bg-red-900/40 border border-red-500/40 p-3 text-xs text-red-200">{error}</div>}
            <div>
              <label className="block text-xs uppercase text-stone-400 mb-1">Administrator Name</label>
              <input className="input-field" required value={form.fullName} onChange={(e) => setForm({ ...form, fullName: e.target.value })} />
            </div>
            <div>
              <label className="block text-xs uppercase text-stone-400 mb-1">Admin Email</label>
              <input className="input-field" type="email" required value={form.email} onChange={(e) => setForm({ ...form, email: e.target.value })} />
            </div>
            <div>
              <label className="block text-xs uppercase text-stone-400 mb-1">Strong Password (min 10 chars)</label>
              <input className="input-field" type="password" minLength={10} required value={form.password} onChange={(e) => setForm({ ...form, password: e.target.value })} />
            </div>
            <button type="submit" className="btn-gold w-full">Initialize Primary Administrator</button>
          </form>
        )}
      </div>
    </div>
  );
};

export const ForgotPasswordPage: React.FC = () => {
  const [email, setEmail] = useState('');
  const [msg, setMsg] = useState('');

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    const { data } = await api.post('/auth/forgot-password', { email });
    setMsg(data.message);
  };

  return (
    <div className="min-h-[75vh] flex items-center justify-center px-4 py-16">
      <div className="w-full max-w-md luxury-card p-8">
        <KeyRound className="w-8 h-8 text-gold-dark mb-4" />
        <h1 className="font-serif text-3xl font-semibold">Reset Password</h1>
        <p className="text-sm text-stone-500 mt-1">Enter your registered email to receive password reset instructions.</p>
        {msg && <div className="mt-4 rounded-lg bg-emerald-50 border border-emerald-200 p-3 text-xs text-emerald-800">{msg}</div>}
        <form onSubmit={handleSubmit} className="mt-5 space-y-4">
          <input className="input-field" type="email" required placeholder="you@example.com" value={email} onChange={(e) => setEmail(e.target.value)} />
          <button type="submit" className="btn-gold w-full">Send Reset Instructions</button>
        </form>
      </div>
    </div>
  );
};
