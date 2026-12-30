import React, { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useQuery, useQueryClient } from '@tanstack/react-query';
import {
  LayoutDashboard, FolderKanban, FileText, CreditCard, FileCheck,
  Bell, User, MessageSquarePlus, Download, CheckCircle, XCircle, LogOut, Home
} from 'lucide-react';
import api, { formatINR } from '../api/client';
import { useAuth } from '../context/AuthContext';

export const CustomerPortal: React.FC = () => {
  const { user, logout } = useAuth();
  const navigate = useNavigate();
  const qc = useQueryClient();
  const [tab, setTab] = useState<'overview' | 'projects' | 'quotations' | 'designs' | 'finance' | 'enquiries' | 'notifications' | 'profile'>('overview');
  const [selectedProjectId, setSelectedProjectId] = useState<string | null>(null);
  const [enqForm, setEnqForm] = useState({ serviceType: 'Turnkey Home Solutions', projectLocation: '', estimatedBudget: '', phone: '', message: '' });
  const [profileMsg, setProfileMsg] = useState('');
  const [profileForm, setProfileForm] = useState({ fullName: '', phone: '', address: '', city: '' });

  const { data: dash } = useQuery({
    queryKey: ['cust-dash'],
    queryFn: async () => {
      const d = (await api.get('/customer/dashboard')).data;
      setProfileForm({
        fullName: d.profile.fullName || '',
        phone: d.profile.phone || '',
        address: d.profile.address || '',
        city: d.profile.city || '',
      });
      return d;
    },
  });

  const { data: projects = [] } = useQuery({ queryKey: ['cust-projects'], queryFn: async () => (await api.get('/customer/projects')).data });
  const { data: quotations = [] } = useQuery({ queryKey: ['cust-quotes'], queryFn: async () => (await api.get('/customer/quotations')).data });
  const { data: designs = [] } = useQuery({ queryKey: ['cust-designs'], queryFn: async () => (await api.get('/customer/designs')).data });
  const { data: documents = [] } = useQuery({ queryKey: ['cust-docs'], queryFn: async () => (await api.get('/customer/documents')).data });
  const { data: invoices = [] } = useQuery({ queryKey: ['cust-invoices'], queryFn: async () => (await api.get('/customer/invoices')).data });
  const { data: payments = [] } = useQuery({ queryKey: ['cust-payments'], queryFn: async () => (await api.get('/customer/payments')).data });
  const { data: enquiries = [] } = useQuery({ queryKey: ['cust-enquiries'], queryFn: async () => (await api.get('/customer/enquiries')).data });
  const { data: notifications = [] } = useQuery({ queryKey: ['cust-notifs'], queryFn: async () => (await api.get('/customer/notifications')).data });

  const downloadBlob = async (url: string, filename: string) => {
    const res = await api.get(url, { responseType: 'blob' });
    const href = URL.createObjectURL(res.data);
    const a = document.createElement('a');
    a.href = href;
    a.download = filename;
    a.click();
    URL.revokeObjectURL(href);
  };

  const decideQuote = async (id: string, decision: 'APPROVED' | 'REJECTED') => {
    const remarks = window.prompt(`Optional remarks for ${decision.toLowerCase()} quotation:`) || '';
    await api.post(`/customer/quotations/${id}/decision`, { decision, remarks });
    qc.invalidateQueries({ queryKey: ['cust-quotes'] });
    qc.invalidateQueries({ queryKey: ['cust-dash'] });
  };

  const submitEnquiry = async (e: React.FormEvent) => {
    e.preventDefault();
    await api.post('/customer/enquiries', {
      fullName: user?.fullName || 'Customer',
      email: user?.email || 'customer@example.com',
      phone: enqForm.phone || dash?.profile?.phone || '9000000000',
      serviceType: enqForm.serviceType,
      projectLocation: enqForm.projectLocation,
      estimatedBudget: enqForm.estimatedBudget,
      message: enqForm.message,
    });
    setEnqForm({ serviceType: 'Turnkey Home Solutions', projectLocation: '', estimatedBudget: '', phone: '', message: '' });
    qc.invalidateQueries({ queryKey: ['cust-enquiries'] });
  };

  const saveProfile = async (e: React.FormEvent) => {
    e.preventDefault();
    await api.put('/customer/profile', profileForm);
    setProfileMsg('Profile updated successfully.');
    qc.invalidateQueries({ queryKey: ['cust-dash'] });
  };

  const markNotifRead = async (id: string) => {
    await api.patch(`/customer/notifications/${id}/read`);
    qc.invalidateQueries({ queryKey: ['cust-notifs'] });
    qc.invalidateQueries({ queryKey: ['cust-dash'] });
  };

  const selectedProject = projects.find((p: any) => p.id === selectedProjectId) || projects[0];

  const menu = [
    { id: 'overview', label: 'Overview', icon: LayoutDashboard },
    { id: 'projects', label: 'My Projects', icon: FolderKanban },
    { id: 'quotations', label: 'Quotations', icon: FileCheck },
    { id: 'designs', label: 'Designs & Docs', icon: FileText },
    { id: 'finance', label: 'Invoices & Payments', icon: CreditCard },
    { id: 'enquiries', label: 'New Enquiry', icon: MessageSquarePlus },
    { id: 'notifications', label: 'Notifications', icon: Bell },
    { id: 'profile', label: 'My Profile', icon: User },
  ] as const;

  return (
    <div className="min-h-screen flex flex-col lg:flex-row bg-ivory">
      <aside className="lg:w-64 bg-charcoal text-white flex flex-col p-5 shrink-0">
        <div className="pb-5 border-b border-white/10">
          <div className="font-serif text-xl font-bold text-gold">SB CONSTRUCTIONS</div>
          <div className="text-[11px] text-stone-400 uppercase tracking-widest mt-0.5">Customer Portal</div>
        </div>

        <nav className="mt-5 space-y-1 flex-1">
          {menu.map(({ id, label, icon: Icon }) => (
            <button
              key={id}
              onClick={() => setTab(id)}
              className={`w-full flex items-center gap-3 px-3.5 py-2.5 rounded-lg text-sm font-medium transition-colors ${
                tab === id ? 'bg-gold text-charcoal font-semibold' : 'text-stone-300 hover:bg-white/10'
              }`}
            >
              <Icon className="w-4 h-4" />
              <span>{label}</span>
              {id === 'notifications' && (dash?.unreadNotifications || 0) > 0 && (
                <span className="ml-auto text-[11px] bg-red-500 text-white px-2 py-0.5 rounded-full">{dash.unreadNotifications}</span>
              )}
            </button>
          ))}
        </nav>

        <div className="pt-4 border-t border-white/10 space-y-2">
          <Link to="/" className="w-full flex items-center gap-2 px-3.5 py-2 rounded-lg text-xs text-stone-300 hover:bg-white/10">
            <Home className="w-4 h-4" /> Public Website
          </Link>
          <button
            onClick={async () => { await logout(); navigate('/login'); }}
            className="w-full flex items-center gap-2 px-3.5 py-2 rounded-lg text-xs text-red-300 hover:bg-white/10"
          >
            <LogOut className="w-4 h-4" /> Sign Out
          </button>
        </div>
      </aside>

      <main className="flex-1 p-6 lg:p-10 max-w-6xl w-full mx-auto">
        <div className="mb-8 flex flex-wrap justify-between items-center gap-4">
          <div>
            <h1 className="font-serif text-3xl sm:text-4xl font-semibold">Welcome, {user?.fullName}</h1>
            <p className="text-sm text-stone-500">Private client workspace — your projects, designs, quotations, and payment ledger</p>
          </div>
        </div>

        {tab === 'overview' && dash && (
          <div className="space-y-6">
            <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
              <div className="luxury-card p-5"><div className="text-xs text-stone-500 uppercase">Active Projects</div><div className="text-3xl font-bold mt-1">{dash.activeProjects}</div></div>
              <div className="luxury-card p-5"><div className="text-xs text-stone-500 uppercase">Pending Quotations</div><div className="text-3xl font-bold mt-1 text-gold-dark">{dash.pendingQuotations}</div></div>
              <div className="luxury-card p-5"><div className="text-xs text-stone-500 uppercase">Total Paid</div><div className="text-2xl font-bold mt-1 text-emerald-700">{formatINR(dash.totalPaid)}</div></div>
              <div className="luxury-card p-5"><div className="text-xs text-stone-500 uppercase">Outstanding Balance</div><div className="text-2xl font-bold mt-1 text-amber-700">{formatINR(dash.outstandingBalance)}</div></div>
            </div>

            <div className="luxury-card p-6">
              <h2 className="font-serif text-2xl font-semibold mb-3">Quick Actions</h2>
              <div className="flex flex-wrap gap-3">
                <button onClick={() => setTab('projects')} className="btn-dark !py-2">Track Project Progress</button>
                <button onClick={() => setTab('quotations')} className="btn-gold !py-2">Review Quotations</button>
                <button onClick={() => setTab('enquiries')} className="btn-outline-gold !py-2">Request New Quote</button>
              </div>
            </div>
          </div>
        )}

        {tab === 'projects' && (
          <div className="space-y-6">
            {projects.length === 0 ? (
              <div className="luxury-card p-8 text-center text-stone-500">No projects assigned yet. Submit an enquiry to begin!</div>
            ) : (
              <>
                <div className="flex flex-wrap gap-2">
                  {projects.map((p: any) => (
                    <button
                      key={p.id}
                      onClick={() => setSelectedProjectId(p.id)}
                      className={`px-4 py-2 rounded-lg text-sm font-semibold ${
                        selectedProject?.id === p.id ? 'bg-charcoal text-gold' : 'bg-white border border-stone-200'
                      }`}
                    >
                      {p.projectCode} — {p.title}
                    </button>
                  ))}
                </div>

                {selectedProject && (
                  <div className="space-y-6">
                    <div className="luxury-card p-6">
                      <div className="flex flex-wrap justify-between gap-4">
                        <div>
                          <span className="text-xs font-bold uppercase text-gold-dark">{selectedProject.category} • {selectedProject.status}</span>
                          <h2 className="font-serif text-3xl font-semibold mt-1">{selectedProject.title}</h2>
                          <p className="text-sm text-stone-500">{selectedProject.location} • Budget: {formatINR(selectedProject.budget)}</p>
                        </div>
                        <div className="text-right">
                          <div className="text-xs uppercase text-stone-500">Overall Completion</div>
                          <div className="text-3xl font-bold text-gold-dark">{selectedProject.progressPercent}%</div>
                          <div className="text-xs text-stone-500">Stage: {selectedProject.currentStage}</div>
                        </div>
                      </div>
                      <div className="mt-4 w-full h-3 rounded-full bg-stone-200 overflow-hidden">
                        <div className="h-full bg-gradient-to-r from-gold-dark to-gold" style={{ width: `${selectedProject.progressPercent}%` }} />
                      </div>
                    </div>

                    <div className="luxury-card p-6">
                      <h3 className="font-serif text-2xl font-semibold mb-4">22-Stage Construction Timeline</h3>
                      <div className="grid grid-cols-1 md:grid-cols-2 gap-3">
                        {selectedProject.milestones?.map((m: any) => (
                          <div key={m.id} className="p-3.5 rounded-xl border border-stone-200 bg-ivory/60 flex items-center justify-between gap-3">
                            <div>
                              <div className="text-xs font-bold text-gold-dark">Stage {m.stageOrder}</div>
                              <div className="font-semibold text-sm">{m.stageName}</div>
                              {m.dueDate && <div className="text-xs text-stone-500">Target: {m.dueDate}</div>}
                            </div>
                            <div className="text-right">
                              <span className={`text-[11px] font-bold px-2.5 py-1 rounded-full ${
                                m.status === 'COMPLETED' ? 'bg-emerald-100 text-emerald-800' :
                                m.status === 'IN_PROGRESS' ? 'bg-amber-100 text-amber-800' : 'bg-stone-200 text-stone-600'
                              }`}>{m.status}</span>
                              <div className="text-xs font-semibold mt-1">{m.progressPercent}%</div>
                            </div>
                          </div>
                        ))}
                      </div>
                    </div>

                    {selectedProject.updates?.length > 0 && (
                      <div className="luxury-card p-6">
                        <h3 className="font-serif text-2xl font-semibold mb-4">Site Progress Updates</h3>
                        <div className="space-y-4">
                          {selectedProject.updates.map((u: any) => (
                            <div key={u.id} className="border-l-2 border-gold pl-4">
                              <div className="font-semibold text-sm">{u.title}</div>
                              <p className="text-sm text-stone-600 mt-1">{u.content}</p>
                              <div className="text-xs text-stone-400 mt-1">{new Date(u.createdAt).toLocaleString()}</div>
                            </div>
                          ))}
                        </div>
                      </div>
                    )}
                  </div>
                )}
              </>
            )}
          </div>
        )}

        {tab === 'quotations' && (
          <div className="space-y-4">
            {quotations.length === 0 ? (
              <div className="luxury-card p-8 text-center text-stone-500">No quotations shared yet.</div>
            ) : quotations.map((q: any) => (
              <div key={q.id} className="luxury-card p-6">
                <div className="flex flex-wrap justify-between items-start gap-4">
                  <div>
                    <div className="text-xs font-bold text-gold-dark">{q.quotationNumber} • {q.status}</div>
                    <h3 className="font-serif text-2xl font-semibold">{q.title}</h3>
                    <div className="text-xs text-stone-500 mt-1">Valid until: {q.validUntil} | GST: {q.gstPercent}%</div>
                  </div>
                  <div className="text-right">
                    <div className="text-2xl font-bold">{formatINR(q.totalAmount)}</div>
                    <div className="flex gap-2 mt-2 justify-end">
                      <button onClick={() => downloadBlob(`/customer/quotations/${q.id}/pdf`, `${q.quotationNumber}.pdf`)} className="btn-dark !py-1.5 !px-3 !text-xs">
                        <Download className="w-3.5 h-3.5" /> PDF
                      </button>
                      {q.status === 'SENT' && (
                        <>
                          <button onClick={() => decideQuote(q.id, 'APPROVED')} className="inline-flex items-center gap-1 px-3 py-1.5 rounded-lg bg-emerald-600 text-white text-xs font-semibold">
                            <CheckCircle className="w-3.5 h-3.5" /> Approve
                          </button>
                          <button onClick={() => decideQuote(q.id, 'REJECTED')} className="inline-flex items-center gap-1 px-3 py-1.5 rounded-lg bg-red-600 text-white text-xs font-semibold">
                            <XCircle className="w-3.5 h-3.5" /> Reject
                          </button>
                        </>
                      )}
                    </div>
                  </div>
                </div>
              </div>
            ))}
          </div>
        )}

        {tab === 'designs' && (
          <div className="space-y-6">
            <div className="luxury-card p-6">
              <h2 className="font-serif text-2xl font-semibold mb-4">Shared Architectural Designs &amp; 3D Renders</h2>
              {designs.length === 0 ? <p className="text-sm text-stone-500">No shared designs yet.</p> : (
                <div className="space-y-3">
                  {designs.map((d: any) => (
                    <div key={d.id} className="flex items-center justify-between p-4 rounded-xl border border-stone-200">
                      <div>
                        <div className="font-semibold text-sm">{d.title} (v{d.versionNumber})</div>
                        <div className="text-xs text-stone-500">{d.designType} • Status: {d.approvalStatus} • {d.originalFileName}</div>
                      </div>
                      <button onClick={() => downloadBlob(`/customer/designs/${d.id}/download`, d.originalFileName)} className="btn-gold !py-1.5 !px-3 !text-xs">
                        <Download className="w-3.5 h-3.5" /> Download
                      </button>
                    </div>
                  ))}
                </div>
              )}
            </div>

            <div className="luxury-card p-6">
              <h2 className="font-serif text-2xl font-semibold mb-4">Project Documents</h2>
              {documents.length === 0 ? <p className="text-sm text-stone-500">No shared documents yet.</p> : (
                <div className="space-y-3">
                  {documents.map((d: any) => (
                    <div key={d.id} className="flex items-center justify-between p-4 rounded-xl border border-stone-200">
                      <div>
                        <div className="font-semibold text-sm">{d.title}</div>
                        <div className="text-xs text-stone-500">{d.category} • {d.originalFileName}</div>
                      </div>
                      <button onClick={() => downloadBlob(`/customer/documents/${d.id}/download`, d.originalFileName)} className="btn-dark !py-1.5 !px-3 !text-xs">
                        <Download className="w-3.5 h-3.5" /> Download
                      </button>
                    </div>
                  ))}
                </div>
              )}
            </div>
          </div>
        )}

        {tab === 'finance' && (
          <div className="space-y-6">
            <div className="luxury-card p-6">
              <h2 className="font-serif text-2xl font-semibold mb-4">Invoices</h2>
              {invoices.length === 0 ? <p className="text-sm text-stone-500">No invoices issued yet.</p> : (
                <div className="overflow-x-auto">
                  <table className="w-full text-sm">
                    <thead><tr className="border-b text-left text-xs uppercase text-stone-500"><th className="py-2">Invoice #</th><th>Title</th><th>Total</th><th>Paid</th><th>Balance</th><th>Status</th><th></th></tr></thead>
                    <tbody>
                      {invoices.map((inv: any) => (
                        <tr key={inv.id} className="border-b">
                          <td className="py-3 font-semibold">{inv.invoiceNumber}</td>
                          <td>{inv.title}</td>
                          <td>{formatINR(inv.totalAmount)}</td>
                          <td className="text-emerald-700">{formatINR(inv.paidAmount)}</td>
                          <td className="font-semibold text-amber-700">{formatINR(inv.balanceAmount)}</td>
                          <td><span className="px-2 py-0.5 rounded-full bg-sand text-xs font-semibold">{inv.status}</span></td>
                          <td>
                            <button onClick={() => downloadBlob(`/customer/invoices/${inv.id}/pdf`, `${inv.invoiceNumber}.pdf`)} className="text-xs font-semibold text-gold-dark hover:underline">
                              PDF
                            </button>
                          </td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              )}
            </div>

            <div className="luxury-card p-6">
              <h2 className="font-serif text-2xl font-semibold mb-4">Payment History</h2>
              {payments.length === 0 ? <p className="text-sm text-stone-500">No payments recorded yet.</p> : (
                <div className="space-y-2 text-sm">
                  {payments.map((p: any) => (
                    <div key={p.id} className="flex justify-between p-3 rounded-lg bg-ivory border border-stone-200">
                      <div><strong>{p.paymentReference}</strong> • {p.invoiceNumber} ({p.paymentMethod})</div>
                      <div className="font-bold text-emerald-700">{formatINR(p.amount)} <span className="text-xs font-normal text-stone-500">on {p.paymentDate}</span></div>
                    </div>
                  ))}
                </div>
              )}
            </div>
          </div>
        )}

        {tab === 'enquiries' && (
          <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
            <div className="luxury-card p-6">
              <h2 className="font-serif text-2xl font-semibold mb-4">Submit New Enquiry / Quotation Request</h2>
              <form onSubmit={submitEnquiry} className="space-y-3">
                <select className="input-field" value={enqForm.serviceType} onChange={(e) => setEnqForm({ ...enqForm, serviceType: e.target.value })}>
                  {['Turnkey Home Solutions', 'Architectural House Planning', '2D Floor Plans', '3D Elevation Design', 'Luxury Interior Design', 'Renovation & Remodeling'].map((s) => <option key={s}>{s}</option>)}
                </select>
                <input className="input-field" placeholder="Site Location" value={enqForm.projectLocation} onChange={(e) => setEnqForm({ ...enqForm, projectLocation: e.target.value })} />
                <input className="input-field" placeholder="Estimated Budget" value={enqForm.estimatedBudget} onChange={(e) => setEnqForm({ ...enqForm, estimatedBudget: e.target.value })} />
                <textarea className="input-field" rows={4} required placeholder="Describe your requirements..." value={enqForm.message} onChange={(e) => setEnqForm({ ...enqForm, message: e.target.value })} />
                <button className="btn-gold w-full" type="submit">Submit Request</button>
              </form>
            </div>
            <div className="luxury-card p-6">
              <h2 className="font-serif text-2xl font-semibold mb-4">My Enquiry History</h2>
              <div className="space-y-3">
                {enquiries.map((e: any) => (
                  <div key={e.id} className="p-3.5 rounded-xl border border-stone-200 text-sm">
                    <div className="flex justify-between font-semibold"><span>{e.enquiryCode} — {e.serviceType}</span><span className="text-xs text-gold-dark">{e.status}</span></div>
                    <p className="text-xs text-stone-600 mt-1">{e.message}</p>
                  </div>
                ))}
              </div>
            </div>
          </div>
        )}

        {tab === 'notifications' && (
          <div className="luxury-card p-6 space-y-3">
            <h2 className="font-serif text-2xl font-semibold">Notifications</h2>
            {notifications.length === 0 ? <p className="text-sm text-stone-500">All caught up!</p> : notifications.map((n: any) => (
              <div key={n.id} className={`p-4 rounded-xl border flex justify-between items-start gap-4 ${n.read ? 'bg-white border-stone-200' : 'bg-amber-50/60 border-gold/40'}`}>
                <div>
                  <div className="font-semibold text-sm">{n.title}</div>
                  <p className="text-xs text-stone-600 mt-1">{n.message}</p>
                </div>
                {!n.read && <button onClick={() => markNotifRead(n.id)} className="text-xs font-semibold text-gold-dark">Mark read</button>}
              </div>
            ))}
          </div>
        )}

        {tab === 'profile' && (
          <div className="luxury-card p-6 max-w-xl">
            <h2 className="font-serif text-2xl font-semibold mb-4">My Profile</h2>
            {profileMsg && <div className="mb-4 rounded-lg bg-emerald-50 border border-emerald-200 p-3 text-xs text-emerald-800">{profileMsg}</div>}
            <form onSubmit={saveProfile} className="space-y-4">
              <div><label className="block text-xs uppercase font-semibold text-stone-600 mb-1">Full Name</label><input className="input-field" value={profileForm.fullName} onChange={(e) => setProfileForm({ ...profileForm, fullName: e.target.value })} required /></div>
              <div><label className="block text-xs uppercase font-semibold text-stone-600 mb-1">Phone</label><input className="input-field" value={profileForm.phone} onChange={(e) => setProfileForm({ ...profileForm, phone: e.target.value })} required /></div>
              <div><label className="block text-xs uppercase font-semibold text-stone-600 mb-1">City</label><input className="input-field" value={profileForm.city} onChange={(e) => setProfileForm({ ...profileForm, city: e.target.value })} /></div>
              <div><label className="block text-xs uppercase font-semibold text-stone-600 mb-1">Address</label><textarea className="input-field" rows={3} value={profileForm.address} onChange={(e) => setProfileForm({ ...profileForm, address: e.target.value })} /></div>
              <button className="btn-gold" type="submit">Save Profile Changes</button>
            </form>
          </div>
        )}
      </main>
    </div>
  );
};
