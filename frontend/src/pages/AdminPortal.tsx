import React, { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useQuery, useQueryClient } from '@tanstack/react-query';
import {
  LayoutDashboard, Users, HardHat, FolderKanban, MessageSquare, FileCheck,
  IndianRupee, Compass, Globe, Download, LogOut, Home, Plus, ArrowRightLeft
} from 'lucide-react';
import { BarChart, Bar, XAxis, YAxis, Tooltip, ResponsiveContainer, Legend } from 'recharts';
import api, { formatINR } from '../api/client';
import { useAuth } from '../context/AuthContext';

const DESIGNATIONS = [
  'Architect', 'Civil Engineer', 'Interior Designer', 'Site Engineer',
  'Project Manager', 'Contractor', 'Site Supervisor', 'Accountant', 'Marketing Executive',
];

export const AdminPortal: React.FC = () => {
  const { user, logout } = useAuth();
  const navigate = useNavigate();
  const qc = useQueryClient();
  const [tab, setTab] = useState<'dashboard' | 'employees' | 'customers' | 'enquiries' | 'projects' | 'designs' | 'quotations' | 'finance' | 'cms'>('dashboard');
  const [toast, setToast] = useState('');

  // Quick creation forms
  const [empForm, setEmpForm] = useState({ fullName: '', email: '', phone: '', designation: 'Architect', department: 'Architecture', joiningDate: new Date().toISOString().slice(0, 10), salary: '900000', address: '' });
  const [custForm, setCustForm] = useState({ fullName: '', email: '', phone: '', city: 'Hyderabad', address: '', notes: '' });
  const [projForm, setProjForm] = useState({ title: '', category: 'Turnkey', customerId: '', location: 'Hyderabad', budget: '5000000', description: '', internalNotes: '' });
  const [selectedProjId, setSelectedProjId] = useState<string | null>(null);
  const [quoteForm, setQuoteForm] = useState({ customerId: '', projectId: '', title: '', discountAmount: '0', gstPercent: '18', itemDesc: 'Turnkey Construction Package', itemType: 'SERVICE', unit: 'sqft', qty: '2000', unitPrice: '2500' });
  const [invForm, setInvForm] = useState({ customerId: '', projectId: '', title: 'Stage Milestone Billing', gstPercent: '18', itemDesc: 'Foundation & Plinth Execution', qty: '1', unitPrice: '500000' });
  const [payForm, setPayForm] = useState({ invoiceId: '', amount: '', paymentMethod: 'NEFT', notes: '' });
  const [expForm, setExpForm] = useState({ projectId: '', expenseCategory: 'MATERIAL', vendorName: '', description: '', amount: '' });
  const [designForm, setDesignForm] = useState({ projectId: '', title: '', designType: '2D_FLOOR_PLAN', versionNumber: '1', sharedWithCustomer: true });
  const [designFile, setDesignFile] = useState<File | null>(null);
  const [testForm, setTestForm] = useState({ clientName: '', projectTitle: '', location: 'Hyderabad', rating: 5, quote: '' });

  const notify = (msg: string) => {
    setToast(msg);
    setTimeout(() => setToast(''), 3000);
  };

  const { data: dashboard } = useQuery({ queryKey: ['admin-dash'], queryFn: async () => (await api.get('/admin/dashboard')).data });
  const { data: employees = [] } = useQuery({ queryKey: ['admin-emps'], queryFn: async () => (await api.get('/admin/employees')).data });
  const { data: customers = [] } = useQuery({ queryKey: ['admin-custs'], queryFn: async () => (await api.get('/admin/customers')).data });
  const { data: enquiries = [] } = useQuery({ queryKey: ['admin-enqs'], queryFn: async () => (await api.get('/admin/enquiries')).data });
  const { data: projects = [] } = useQuery({ queryKey: ['admin-projs'], queryFn: async () => (await api.get('/admin/projects')).data });
  const { data: designs = [] } = useQuery({ queryKey: ['admin-designs'], queryFn: async () => (await api.get('/admin/designs')).data });
  const { data: quotations = [] } = useQuery({ queryKey: ['admin-quotes'], queryFn: async () => (await api.get('/admin/quotations')).data });
  const { data: invoices = [] } = useQuery({ queryKey: ['admin-invoices'], queryFn: async () => (await api.get('/admin/invoices')).data });
  const { data: payments = [] } = useQuery({ queryKey: ['admin-payments'], queryFn: async () => (await api.get('/admin/payments')).data });
  const { data: expenses = [] } = useQuery({ queryKey: ['admin-expenses'], queryFn: async () => (await api.get('/admin/expenses')).data });
  const { data: testimonials = [] } = useQuery({ queryKey: ['admin-tests'], queryFn: async () => (await api.get('/admin/cms/testimonials')).data });

  const downloadBlob = async (url: string, filename: string) => {
    const res = await api.get(url, { responseType: 'blob' });
    const href = URL.createObjectURL(res.data);
    const a = document.createElement('a');
    a.href = href;
    a.download = filename;
    a.click();
    URL.revokeObjectURL(href);
  };

  const createEmployee = async (e: React.FormEvent) => {
    e.preventDefault();
    await api.post('/admin/employees', { ...empForm, salary: Number(empForm.salary) });
    setEmpForm({ fullName: '', email: '', phone: '', designation: 'Architect', department: 'Architecture', joiningDate: new Date().toISOString().slice(0, 10), salary: '900000', address: '' });
    qc.invalidateQueries({ queryKey: ['admin-emps'] });
    qc.invalidateQueries({ queryKey: ['admin-dash'] });
    notify('Employee added successfully.');
  };

  const createCustomer = async (e: React.FormEvent) => {
    e.preventDefault();
    await api.post('/admin/customers', custForm);
    setCustForm({ fullName: '', email: '', phone: '', city: 'Hyderabad', address: '', notes: '' });
    qc.invalidateQueries({ queryKey: ['admin-custs'] });
    qc.invalidateQueries({ queryKey: ['admin-dash'] });
    notify('Customer created successfully.');
  };

  const createProject = async (e: React.FormEvent) => {
    e.preventDefault();
    await api.post('/admin/projects', { ...projForm, budget: Number(projForm.budget), initialize22Stages: true });
    setProjForm({ title: '', category: 'Turnkey', customerId: '', location: 'Hyderabad', budget: '5000000', description: '', internalNotes: '' });
    qc.invalidateQueries({ queryKey: ['admin-projs'] });
    qc.invalidateQueries({ queryKey: ['admin-dash'] });
    notify('22-stage project created.');
  };

  const convertEnquiry = async (id: string) => {
    await api.post(`/admin/enquiries/${id}/convert`);
    qc.invalidateQueries({ queryKey: ['admin-enqs'] });
    qc.invalidateQueries({ queryKey: ['admin-projs'] });
    qc.invalidateQueries({ queryKey: ['admin-dash'] });
    notify('Enquiry converted to an active 22-stage project.');
  };

  const advanceMilestone = async (m: any) => {
    const nextStatus = m.status === 'PENDING' ? 'IN_PROGRESS' : 'COMPLETED';
    const nextPct = nextStatus === 'COMPLETED' ? 100 : 50;
    await api.put(`/admin/milestones/${m.id}`, { status: nextStatus, progressPercent: nextPct });
    qc.invalidateQueries({ queryKey: ['admin-projs'] });
    notify(`Milestone "${m.stageName}" updated to ${nextStatus}`);
  };

  const createQuotation = async (e: React.FormEvent) => {
    e.preventDefault();
    await api.post('/admin/quotations', {
      customerId: quoteForm.customerId,
      projectId: quoteForm.projectId || null,
      title: quoteForm.title,
      discountAmount: Number(quoteForm.discountAmount || 0),
      gstPercent: Number(quoteForm.gstPercent || 18),
      sharedWithCustomer: true,
      items: [{
        itemType: quoteForm.itemType,
        description: quoteForm.itemDesc,
        unit: quoteForm.unit,
        quantity: Number(quoteForm.qty),
        unitPrice: Number(quoteForm.unitPrice),
      }],
    });
    qc.invalidateQueries({ queryKey: ['admin-quotes'] });
    qc.invalidateQueries({ queryKey: ['admin-dash'] });
    notify('Quotation generated and shared with customer.');
  };

  const createInvoice = async (e: React.FormEvent) => {
    e.preventDefault();
    await api.post('/admin/invoices', {
      customerId: invForm.customerId,
      projectId: invForm.projectId || null,
      title: invForm.title,
      gstPercent: Number(invForm.gstPercent || 18),
      items: [{ description: invForm.itemDesc, quantity: Number(invForm.qty), unitPrice: Number(invForm.unitPrice) }],
    });
    qc.invalidateQueries({ queryKey: ['admin-invoices'] });
    qc.invalidateQueries({ queryKey: ['admin-dash'] });
    notify('Invoice created.');
  };

  const recordPayment = async (e: React.FormEvent) => {
    e.preventDefault();
    await api.post('/admin/payments', { ...payForm, amount: Number(payForm.amount) });
    setPayForm({ invoiceId: '', amount: '', paymentMethod: 'NEFT', notes: '' });
    qc.invalidateQueries({ queryKey: ['admin-payments'] });
    qc.invalidateQueries({ queryKey: ['admin-invoices'] });
    qc.invalidateQueries({ queryKey: ['admin-dash'] });
    notify('Payment recorded and invoice balance updated.');
  };

  const recordExpense = async (e: React.FormEvent) => {
    e.preventDefault();
    await api.post('/admin/expenses', { ...expForm, projectId: expForm.projectId || null, amount: Number(expForm.amount) });
    setExpForm({ projectId: '', expenseCategory: 'MATERIAL', vendorName: '', description: '', amount: '' });
    qc.invalidateQueries({ queryKey: ['admin-expenses'] });
    qc.invalidateQueries({ queryKey: ['admin-dash'] });
    notify('Expense recorded.');
  };

  const uploadDesign = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!designFile || !designForm.projectId) return;
    const fd = new FormData();
    fd.append('title', designForm.title);
    fd.append('designType', designForm.designType);
    fd.append('versionNumber', designForm.versionNumber);
    fd.append('sharedWithCustomer', String(designForm.sharedWithCustomer));
    fd.append('file', designFile);
    await api.post(`/admin/projects/${designForm.projectId}/designs`, fd, { headers: { 'Content-Type': 'multipart/form-data' } });
    setDesignFile(null);
    qc.invalidateQueries({ queryKey: ['admin-designs'] });
    notify('Architectural design uploaded securely.');
  };

  const createTestimonial = async (e: React.FormEvent) => {
    e.preventDefault();
    await api.post('/admin/cms/testimonials', testForm);
    setTestForm({ clientName: '', projectTitle: '', location: 'Hyderabad', rating: 5, quote: '' });
    qc.invalidateQueries({ queryKey: ['admin-tests'] });
    notify('Testimonial published.');
  };

  const activeProject = projects.find((p: any) => p.id === selectedProjId) || projects[0];

  const navItems = [
    { id: 'dashboard', label: 'Analytics & Audit', icon: LayoutDashboard },
    { id: 'employees', label: 'Employees (HR)', icon: HardHat },
    { id: 'customers', label: 'Customers CRM', icon: Users },
    { id: 'enquiries', label: 'Enquiries', icon: MessageSquare },
    { id: 'projects', label: '22-Stage Projects', icon: FolderKanban },
    { id: 'designs', label: 'Architectural Designs', icon: Compass },
    { id: 'quotations', label: 'Quotations & PDF', icon: FileCheck },
    { id: 'finance', label: 'Invoices & Finance', icon: IndianRupee },
    { id: 'cms', label: 'Website CMS & CSV', icon: Globe },
  ] as const;

  return (
    <div className="min-h-screen flex flex-col lg:flex-row bg-stone-100">
      <aside className="lg:w-64 bg-charcoal text-white flex flex-col p-5 shrink-0">
        <div className="pb-5 border-b border-white/10">
          <div className="font-serif text-xl font-bold text-gold">SB CONSTRUCTIONS</div>
          <div className="text-[11px] text-stone-400 uppercase tracking-widest mt-0.5">Enterprise Admin</div>
        </div>
        <nav className="mt-4 space-y-1 flex-1">
          {navItems.map(({ id, label, icon: Icon }) => (
            <button
              key={id}
              onClick={() => setTab(id)}
              className={`w-full flex items-center gap-3 px-3.5 py-2.5 rounded-lg text-sm font-medium transition-colors ${
                tab === id ? 'bg-gold text-charcoal font-semibold' : 'text-stone-300 hover:bg-white/10'
              }`}
            >
              <Icon className="w-4 h-4" />
              <span>{label}</span>
            </button>
          ))}
        </nav>
        <div className="pt-4 border-t border-white/10 space-y-2 text-xs">
          <div className="text-stone-400 px-3 truncate">{user?.email}</div>
          <Link to="/" className="flex items-center gap-2 px-3 py-2 rounded-lg text-stone-300 hover:bg-white/10"><Home className="w-4 h-4" /> View Website</Link>
          <button onClick={async () => { await logout(); navigate('/login'); }} className="w-full flex items-center gap-2 px-3 py-2 rounded-lg text-red-300 hover:bg-white/10">
            <LogOut className="w-4 h-4" /> Sign Out
          </button>
        </div>
      </aside>

      <main className="flex-1 p-6 lg:p-8 max-w-7xl w-full mx-auto">
        {toast && <div className="fixed bottom-5 right-5 z-50 bg-charcoal text-gold border border-gold/40 px-4 py-3 rounded-xl text-sm shadow-xl">{toast}</div>}

        {tab === 'dashboard' && dashboard && (
          <div className="space-y-6">
            <h1 className="font-serif text-4xl font-semibold">Executive Operations Dashboard</h1>
            <div className="grid grid-cols-2 lg:grid-cols-4 gap-4">
              <div className="luxury-card p-5"><div className="text-xs uppercase text-stone-500">Total Revenue</div><div className="text-2xl font-bold text-emerald-700 mt-1">{formatINR(dashboard.totalRevenue)}</div></div>
              <div className="luxury-card p-5"><div className="text-xs uppercase text-stone-500">Outstanding Receivables</div><div className="text-2xl font-bold text-amber-700 mt-1">{formatINR(dashboard.outstandingPayments)}</div></div>
              <div className="luxury-card p-5"><div className="text-xs uppercase text-stone-500">Projects (Active / Total)</div><div className="text-2xl font-bold mt-1">{dashboard.activeProjects} / {dashboard.totalProjects}</div></div>
              <div className="luxury-card p-5"><div className="text-xs uppercase text-stone-500">Pending Enquiries</div><div className="text-2xl font-bold text-gold-dark mt-1">{dashboard.pendingEnquiries}</div></div>
              <div className="luxury-card p-5"><div className="text-xs uppercase text-stone-500">Customers</div><div className="text-2xl font-bold mt-1">{dashboard.totalCustomers}</div></div>
              <div className="luxury-card p-5"><div className="text-xs uppercase text-stone-500">Employees</div><div className="text-2xl font-bold mt-1">{dashboard.totalEmployees}</div></div>
              <div className="luxury-card p-5"><div className="text-xs uppercase text-stone-500">Pending Quotations</div><div className="text-2xl font-bold mt-1">{dashboard.pendingQuotations}</div></div>
              <div className="luxury-card p-5"><div className="text-xs uppercase text-stone-500">Total Expenses</div><div className="text-2xl font-bold text-red-700 mt-1">{formatINR(dashboard.totalExpenses)}</div></div>
            </div>

            <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
              <div className="lg:col-span-2 luxury-card p-6">
                <h2 className="font-serif text-2xl font-semibold mb-4">6-Month Revenue vs Expenses</h2>
                <div className="h-64">
                  <ResponsiveContainer width="100%" height="100%">
                    <BarChart data={dashboard.financeSeries}>
                      <XAxis dataKey="month" fontSize={12} />
                      <YAxis fontSize={12} />
                      <Tooltip />
                      <Legend />
                      <Bar dataKey="revenue" name="Revenue (INR)" fill="#C5A059" radius={[6, 6, 0, 0]} />
                      <Bar dataKey="expenses" name="Expenses (INR)" fill="#141416" radius={[6, 6, 0, 0]} />
                    </BarChart>
                  </ResponsiveContainer>
                </div>
              </div>

              <div className="luxury-card p-6">
                <h2 className="font-serif text-2xl font-semibold mb-4">Recent Audit Logs</h2>
                <div className="space-y-2.5 max-h-64 overflow-y-auto text-xs">
                  {dashboard.recentActivities?.map((a: any) => (
                    <div key={a.id} className="pb-2 border-b border-stone-100">
                      <div className="font-semibold text-charcoal">{a.action} <span className="text-gold-dark">({a.entityType})</span></div>
                      <div className="text-stone-500">{a.details} — {a.actorEmail}</div>
                    </div>
                  ))}
                </div>
              </div>
            </div>
          </div>
        )}

        {tab === 'employees' && (
          <div className="space-y-6">
            <div className="flex justify-between items-center">
              <h1 className="font-serif text-3xl font-semibold">Employee Administration (Restricted Salary Access)</h1>
              <button onClick={() => downloadBlob('/admin/reports/employees/csv', 'sb-employees.csv')} className="btn-dark !py-2 !text-xs"><Download className="w-4 h-4" /> Export CSV</button>
            </div>
            <form onSubmit={createEmployee} className="luxury-card p-6 grid grid-cols-1 md:grid-cols-4 gap-3">
              <input className="input-field" placeholder="Full Name *" required value={empForm.fullName} onChange={(e) => setEmpForm({ ...empForm, fullName: e.target.value })} />
              <input className="input-field" type="email" placeholder="Email *" required value={empForm.email} onChange={(e) => setEmpForm({ ...empForm, email: e.target.value })} />
              <input className="input-field" placeholder="Phone *" required value={empForm.phone} onChange={(e) => setEmpForm({ ...empForm, phone: e.target.value })} />
              <select className="input-field" value={empForm.designation} onChange={(e) => setEmpForm({ ...empForm, designation: e.target.value })}>
                {DESIGNATIONS.map((d) => <option key={d}>{d}</option>)}
              </select>
              <input className="input-field" placeholder="Department *" required value={empForm.department} onChange={(e) => setEmpForm({ ...empForm, department: e.target.value })} />
              <input className="input-field" type="date" required value={empForm.joiningDate} onChange={(e) => setEmpForm({ ...empForm, joiningDate: e.target.value })} />
              <input className="input-field" type="number" placeholder="Annual Salary (INR) *" required value={empForm.salary} onChange={(e) => setEmpForm({ ...empForm, salary: e.target.value })} />
              <button className="btn-gold" type="submit"><Plus className="w-4 h-4" /> Add Employee</button>
            </form>

            <div className="luxury-card p-6 overflow-x-auto">
              <table className="w-full text-sm">
                <thead><tr className="border-b text-left text-xs uppercase text-stone-500"><th className="py-2">Code</th><th>Name</th><th>Designation</th><th>Department</th><th>Salary (Admin Only)</th><th>Status</th><th></th></tr></thead>
                <tbody>
                  {employees.map((e: any) => (
                    <tr key={e.id} className="border-b">
                      <td className="py-2.5 font-mono text-xs">{e.employeeCode}</td>
                      <td className="font-semibold">{e.fullName}<div className="text-xs font-normal text-stone-500">{e.email}</div></td>
                      <td>{e.designation}</td>
                      <td>{e.department}</td>
                      <td className="font-semibold">{formatINR(e.salary)}</td>
                      <td><span className="px-2 py-0.5 rounded-full bg-emerald-100 text-emerald-800 text-xs font-semibold">{e.status}</span></td>
                      <td>
                        <button onClick={async () => { await api.delete(`/admin/employees/${e.id}`); qc.invalidateQueries({ queryKey: ['admin-emps'] }); notify('Employee deactivated.'); }} className="text-xs text-red-600 hover:underline">
                          Deactivate
                        </button>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </div>
        )}

        {tab === 'customers' && (
          <div className="space-y-6">
            <h1 className="font-serif text-3xl font-semibold">Customer CRM</h1>
            <form onSubmit={createCustomer} className="luxury-card p-6 grid grid-cols-1 md:grid-cols-3 gap-3">
              <input className="input-field" placeholder="Full Name *" required value={custForm.fullName} onChange={(e) => setCustForm({ ...custForm, fullName: e.target.value })} />
              <input className="input-field" type="email" placeholder="Email *" required value={custForm.email} onChange={(e) => setCustForm({ ...custForm, email: e.target.value })} />
              <input className="input-field" placeholder="Phone *" required value={custForm.phone} onChange={(e) => setCustForm({ ...custForm, phone: e.target.value })} />
              <input className="input-field" placeholder="City" value={custForm.city} onChange={(e) => setCustForm({ ...custForm, city: e.target.value })} />
              <input className="input-field" placeholder="Address" value={custForm.address} onChange={(e) => setCustForm({ ...custForm, address: e.target.value })} />
              <button className="btn-gold" type="submit"><Plus className="w-4 h-4" /> Add Customer</button>
            </form>
            <div className="luxury-card p-6 overflow-x-auto">
              <table className="w-full text-sm">
                <thead><tr className="border-b text-left text-xs uppercase text-stone-500"><th className="py-2">Code</th><th>Name</th><th>Contact</th><th>City</th><th>Status</th></tr></thead>
                <tbody>
                  {customers.map((c: any) => (
                    <tr key={c.id} className="border-b">
                      <td className="py-2.5 font-mono text-xs">{c.customerCode}</td>
                      <td className="font-semibold">{c.fullName}</td>
                      <td>{c.email} • {c.phone}</td>
                      <td>{c.city}</td>
                      <td><span className="px-2 py-0.5 rounded-full bg-sand text-xs font-semibold">{c.status}</span></td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </div>
        )}

        {tab === 'enquiries' && (
          <div className="space-y-4">
            <h1 className="font-serif text-3xl font-semibold">Enquiry Pipeline</h1>
            {enquiries.map((enq: any) => (
              <div key={enq.id} className="luxury-card p-5 flex flex-wrap justify-between items-center gap-4">
                <div>
                  <div className="text-xs font-bold text-gold-dark">{enq.enquiryCode} • {enq.status} • {enq.serviceType}</div>
                  <div className="font-semibold text-base mt-0.5">{enq.fullName} ({enq.phone} / {enq.email})</div>
                  <p className="text-xs text-stone-600 mt-1">{enq.message}</p>
                </div>
                {enq.status !== 'CONVERTED' && (
                  <button onClick={() => convertEnquiry(enq.id)} className="btn-gold !py-2 !text-xs">
                    <ArrowRightLeft className="w-3.5 h-3.5" /> Convert to 22-Stage Project
                  </button>
                )}
              </div>
            ))}
          </div>
        )}

        {tab === 'projects' && (
          <div className="space-y-6">
            <h1 className="font-serif text-3xl font-semibold">Projects &amp; 22-Stage Construction Lifecycle</h1>
            <form onSubmit={createProject} className="luxury-card p-6 grid grid-cols-1 md:grid-cols-3 gap-3">
              <input className="input-field" placeholder="Project Title *" required value={projForm.title} onChange={(e) => setProjForm({ ...projForm, title: e.target.value })} />
              <select className="input-field" required value={projForm.customerId} onChange={(e) => setProjForm({ ...projForm, customerId: e.target.value })}>
                <option value="">Select Customer *</option>
                {customers.map((c: any) => <option key={c.id} value={c.id}>{c.fullName} ({c.customerCode})</option>)}
              </select>
              <input className="input-field" placeholder="Location *" required value={projForm.location} onChange={(e) => setProjForm({ ...projForm, location: e.target.value })} />
              <input className="input-field" type="number" placeholder="Budget (INR) *" required value={projForm.budget} onChange={(e) => setProjForm({ ...projForm, budget: e.target.value })} />
              <input className="input-field" placeholder="Private Admin Internal Notes" value={projForm.internalNotes} onChange={(e) => setProjForm({ ...projForm, internalNotes: e.target.value })} />
              <button className="btn-gold" type="submit"><Plus className="w-4 h-4" /> Create 22-Stage Project</button>
            </form>

            {projects.length > 0 && (
              <div className="space-y-4">
                <div className="flex flex-wrap gap-2">
                  {projects.map((p: any) => (
                    <button key={p.id} onClick={() => setSelectedProjId(p.id)} className={`px-3.5 py-2 rounded-lg text-xs font-semibold ${activeProject?.id === p.id ? 'bg-charcoal text-gold' : 'bg-white border'}`}>
                      {p.projectCode}: {p.title} ({p.progressPercent}%)
                    </button>
                  ))}
                </div>
                {activeProject && (
                  <div className="luxury-card p-6">
                    <div className="flex justify-between items-center mb-4">
                      <div>
                        <h2 className="font-serif text-2xl font-semibold">{activeProject.title}</h2>
                        <div className="text-xs text-stone-500">Client: {activeProject.customerName} • Budget: {formatINR(activeProject.budget)} • Progress: {activeProject.progressPercent}%</div>
                      </div>
                    </div>
                    <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-2.5">
                      {activeProject.milestones?.map((m: any) => (
                        <div key={m.id} className="p-3 rounded-xl border border-stone-200 flex items-center justify-between gap-2 text-xs">
                          <div>
                            <div className="font-bold">{m.stageOrder}. {m.stageName}</div>
                            <div className="text-stone-500">{m.status} ({m.progressPercent}%)</div>
                          </div>
                          {m.status !== 'COMPLETED' && (
                            <button onClick={() => advanceMilestone(m)} className="px-2.5 py-1 rounded bg-charcoal text-gold font-semibold">
                              Advance
                            </button>
                          )}
                        </div>
                      ))}
                    </div>
                  </div>
                )}
              </div>
            )}
          </div>
        )}

        {tab === 'designs' && (
          <div className="space-y-6">
            <h1 className="font-serif text-3xl font-semibold">Architectural Design &amp; Versioning Vault</h1>
            <form onSubmit={uploadDesign} className="luxury-card p-6 grid grid-cols-1 md:grid-cols-3 gap-3">
              <select className="input-field" required value={designForm.projectId} onChange={(e) => setDesignForm({ ...designForm, projectId: e.target.value })}>
                <option value="">Select Project *</option>
                {projects.map((p: any) => <option key={p.id} value={p.id}>{p.title}</option>)}
              </select>
              <input className="input-field" placeholder="Design Title (e.g. Ground Floor Plan)" required value={designForm.title} onChange={(e) => setDesignForm({ ...designForm, title: e.target.value })} />
              <select className="input-field" value={designForm.designType} onChange={(e) => setDesignForm({ ...designForm, designType: e.target.value })}>
                {['2D_FLOOR_PLAN', '3D_ELEVATION', 'STRUCTURAL_DRAWING', 'INTERIOR_DESIGN', 'CAD_DWG', 'MATERIAL_SPEC'].map((t) => <option key={t}>{t}</option>)}
              </select>
              <input className="input-field" type="file" required onChange={(e) => setDesignFile(e.target.files?.[0] || null)} />
              <label className="flex items-center gap-2 text-sm"><input type="checkbox" checked={designForm.sharedWithCustomer} onChange={(e) => setDesignForm({ ...designForm, sharedWithCustomer: e.target.checked })} /> Share with Customer Portal</label>
              <button className="btn-gold" type="submit">Upload Design File</button>
            </form>
            <div className="luxury-card p-6 space-y-3">
              {designs.map((d: any) => (
                <div key={d.id} className="p-4 rounded-xl border flex flex-wrap justify-between items-center gap-3 text-sm">
                  <div>
                    <strong>{d.title} (v{d.versionNumber})</strong> — {d.projectTitle}
                    <div className="text-xs text-stone-500">{d.designType} • {d.approvalStatus} • Shared: {d.sharedWithCustomer ? 'Yes' : 'Private'}</div>
                  </div>
                  <div className="flex gap-2">
                    <button onClick={async () => { await api.put(`/admin/designs/${d.id}/status`, { approvalStatus: 'APPROVED', sharedWithCustomer: true }); qc.invalidateQueries({ queryKey: ['admin-designs'] }); notify('Design approved.'); }} className="px-3 py-1.5 rounded bg-emerald-600 text-white text-xs font-semibold">Approve</button>
                    <button onClick={() => downloadBlob(`/admin/designs/${d.id}/download`, d.originalFileName)} className="btn-dark !py-1.5 !px-3 !text-xs">Download</button>
                  </div>
                </div>
              ))}
            </div>
          </div>
        )}

        {tab === 'quotations' && (
          <div className="space-y-6">
            <h1 className="font-serif text-3xl font-semibold">Quotation Builder (BigDecimal + GST + PDF)</h1>
            <form onSubmit={createQuotation} className="luxury-card p-6 grid grid-cols-1 md:grid-cols-3 gap-3">
              <select className="input-field" required value={quoteForm.customerId} onChange={(e) => setQuoteForm({ ...quoteForm, customerId: e.target.value })}>
                <option value="">Select Customer *</option>
                {customers.map((c: any) => <option key={c.id} value={c.id}>{c.fullName}</option>)}
              </select>
              <input className="input-field" placeholder="Quotation Title *" required value={quoteForm.title} onChange={(e) => setQuoteForm({ ...quoteForm, title: e.target.value })} />
              <input className="input-field" placeholder="BOQ Item Description *" required value={quoteForm.itemDesc} onChange={(e) => setQuoteForm({ ...quoteForm, itemDesc: e.target.value })} />
              <input className="input-field" type="number" placeholder="Quantity *" required value={quoteForm.qty} onChange={(e) => setQuoteForm({ ...quoteForm, qty: e.target.value })} />
              <input className="input-field" type="number" placeholder="Unit Price (INR) *" required value={quoteForm.unitPrice} onChange={(e) => setQuoteForm({ ...quoteForm, unitPrice: e.target.value })} />
              <button className="btn-gold" type="submit">Generate &amp; Share Quotation</button>
            </form>
            <div className="luxury-card p-6 space-y-3">
              {quotations.map((q: any) => (
                <div key={q.id} className="p-4 rounded-xl border flex justify-between items-center text-sm">
                  <div><strong>{q.quotationNumber}</strong> — {q.title} ({q.customerName}) <span className="ml-2 px-2 py-0.5 rounded bg-sand text-xs font-semibold">{q.status}</span></div>
                  <div className="flex items-center gap-4">
                    <strong>{formatINR(q.totalAmount)}</strong>
                    <button onClick={() => downloadBlob(`/admin/quotations/${q.id}/pdf`, `${q.quotationNumber}.pdf`)} className="btn-dark !py-1.5 !px-3 !text-xs"><Download className="w-3.5 h-3.5" /> PDF</button>
                  </div>
                </div>
              ))}
            </div>
          </div>
        )}

        {tab === 'finance' && (
          <div className="space-y-6">
            <h1 className="font-serif text-3xl font-semibold">Financial Accounting (Invoices, Payments &amp; Expenses)</h1>
            <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
              <form onSubmit={createInvoice} className="luxury-card p-5 space-y-3">
                <h3 className="font-serif text-xl font-semibold">Issue Invoice</h3>
                <select className="input-field" required value={invForm.customerId} onChange={(e) => setInvForm({ ...invForm, customerId: e.target.value })}>
                  <option value="">Customer *</option>
                  {customers.map((c: any) => <option key={c.id} value={c.id}>{c.fullName}</option>)}
                </select>
                <input className="input-field" placeholder="Invoice Title" required value={invForm.title} onChange={(e) => setInvForm({ ...invForm, title: e.target.value })} />
                <input className="input-field" type="number" placeholder="Base Amount (INR)" required value={invForm.unitPrice} onChange={(e) => setInvForm({ ...invForm, unitPrice: e.target.value })} />
                <button className="btn-gold w-full" type="submit">Issue Tax Invoice</button>
              </form>

              <form onSubmit={recordPayment} className="luxury-card p-5 space-y-3">
                <h3 className="font-serif text-xl font-semibold">Record Payment</h3>
                <select className="input-field" required value={payForm.invoiceId} onChange={(e) => setPayForm({ ...payForm, invoiceId: e.target.value })}>
                  <option value="">Select Invoice *</option>
                  {invoices.filter((i: any) => Number(i.balanceAmount) > 0).map((i: any) => <option key={i.id} value={i.id}>{i.invoiceNumber} — Bal: {formatINR(i.balanceAmount)}</option>)}
                </select>
                <input className="input-field" type="number" placeholder="Amount Received (INR)" required value={payForm.amount} onChange={(e) => setPayForm({ ...payForm, amount: e.target.value })} />
                <select className="input-field" value={payForm.paymentMethod} onChange={(e) => setPayForm({ ...payForm, paymentMethod: e.target.value })}>
                  {['NEFT', 'RTGS', 'UPI', 'CHEQUE', 'BANK_TRANSFER'].map((m) => <option key={m}>{m}</option>)}
                </select>
                <button className="btn-dark w-full" type="submit">Record Payment</button>
              </form>

              <form onSubmit={recordExpense} className="luxury-card p-5 space-y-3">
                <h3 className="font-serif text-xl font-semibold">Log Project Expense</h3>
                <select className="input-field" value={expForm.expenseCategory} onChange={(e) => setExpForm({ ...expForm, expenseCategory: e.target.value })}>
                  {['MATERIAL', 'LABOUR', 'EQUIPMENT', 'SUBCONTRACTOR', 'OPERATIONS'].map((c) => <option key={c}>{c}</option>)}
                </select>
                <input className="input-field" placeholder="Description *" required value={expForm.description} onChange={(e) => setExpForm({ ...expForm, description: e.target.value })} />
                <input className="input-field" type="number" placeholder="Amount (INR) *" required value={expForm.amount} onChange={(e) => setExpForm({ ...expForm, amount: e.target.value })} />
                <button className="btn-outline-gold w-full" type="submit">Record Expense</button>
              </form>
            </div>

            <div className="luxury-card p-6">
              <h3 className="font-serif text-xl font-semibold mb-3">Recent Invoices ({invoices.length}) • Payments ({payments.length}) • Expenses ({expenses.length})</h3>
              <div className="space-y-2 text-sm">
                {invoices.map((i: any) => (
                  <div key={i.id} className="flex justify-between items-center p-3 rounded-lg border">
                    <div><strong>{i.invoiceNumber}</strong> — {i.customerName} ({i.status})</div>
                    <div className="flex items-center gap-3">
                      <span>Total: <strong>{formatINR(i.totalAmount)}</strong> | Bal: <strong className="text-amber-700">{formatINR(i.balanceAmount)}</strong></span>
                      <button onClick={() => downloadBlob(`/admin/invoices/${i.id}/pdf`, `${i.invoiceNumber}.pdf`)} className="text-xs font-semibold text-gold-dark hover:underline">PDF</button>
                    </div>
                  </div>
                ))}
              </div>
            </div>
          </div>
        )}

        {tab === 'cms' && (
          <div className="space-y-6">
            <h1 className="font-serif text-3xl font-semibold">Website CMS &amp; Exportable Business Reports</h1>
            <div className="luxury-card p-6">
              <h2 className="font-serif text-2xl font-semibold mb-3">Export Enterprise CSV Reports</h2>
              <div className="flex flex-wrap gap-2.5">
                {['customers', 'employees', 'projects', 'revenue', 'expenses', 'outstanding'].map((type) => (
                  <button key={type} onClick={() => downloadBlob(`/admin/reports/${type}/csv`, `sb-${type}-report.csv`)} className="btn-dark !py-2 !px-4 !text-xs capitalize">
                    <Download className="w-3.5 h-3.5" /> {type} CSV
                  </button>
                ))}
              </div>
            </div>

            <div className="luxury-card p-6">
              <h2 className="font-serif text-2xl font-semibold mb-4">Publish Client Testimonial</h2>
              <form onSubmit={createTestimonial} className="grid grid-cols-1 md:grid-cols-2 gap-3 mb-6">
                <input className="input-field" placeholder="Client Name *" required value={testForm.clientName} onChange={(e) => setTestForm({ ...testForm, clientName: e.target.value })} />
                <input className="input-field" placeholder="Project Title" value={testForm.projectTitle} onChange={(e) => setTestForm({ ...testForm, projectTitle: e.target.value })} />
                <textarea className="input-field md:col-span-2" rows={3} placeholder="Client Quote *" required value={testForm.quote} onChange={(e) => setTestForm({ ...testForm, quote: e.target.value })} />
                <button className="btn-gold w-fit" type="submit">Publish Testimonial</button>
              </form>
              <div className="space-y-2 text-sm">
                {testimonials.map((t: any) => (
                  <div key={t.id} className="p-3 rounded-lg border flex justify-between items-center">
                    <div><strong>{t.clientName}</strong> — “{t.quote.slice(0, 90)}...”</div>
                    <button onClick={async () => { await api.delete(`/admin/cms/testimonials/${t.id}`); qc.invalidateQueries({ queryKey: ['admin-tests'] }); }} className="text-xs text-red-600">Delete</button>
                  </div>
                ))}
              </div>
            </div>
          </div>
        )}
      </main>
    </div>
  );
};
