import React, { useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import { useQuery } from '@tanstack/react-query';
import {
  ArrowLeft, ArrowRight, CheckCircle2, MapPin, Ruler, Search,
  Star, Phone, Mail, MessageCircle, ChevronDown
} from 'lucide-react';
import api from '../api/client';

export const AboutPage: React.FC = () => (
  <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-20">
    <div className="max-w-3xl">
      <span className="text-xs font-bold uppercase tracking-[0.22em] text-gold-dark">About SB Constructions</span>
      <h1 className="font-serif text-5xl font-semibold mt-2">Architecture Driven by Structural Integrity &amp; Craft.</h1>
      <p className="text-stone-600 mt-5 text-lg leading-relaxed">
        SB Constructions is a full-service architectural design, structural engineering, interior design, and turnkey construction enterprise. We eliminate the fragmentation between architects, contractors, and clients through unified execution and real-time digital project governance.
      </p>
    </div>

    <div className="mt-14 grid grid-cols-1 lg:grid-cols-12 gap-10 items-center bg-sand/70 rounded-3xl p-8 sm:p-12 border border-stone-200">
      <div className="lg:col-span-4">
        <img
          src="/images/founder.jpg"
          alt="Founder & Managing Director — SB Constructions"
          className="rounded-2xl shadow-xl w-full object-cover object-top aspect-[4/4.3]"
        />
      </div>
      <div className="lg:col-span-8">
        <div className="text-xs uppercase tracking-[0.2em] text-gold-dark font-bold">Executive Leadership</div>
        <h2 className="font-serif text-3xl sm:text-4xl font-semibold mt-2">Founder &amp; Managing Director</h2>
        <p className="text-stone-700 mt-4 leading-relaxed">
          Dedicated to elevating residential and commercial construction standards across India, our leadership champions transparent BOQ pricing, IS-certified structural engineering, curated luxury materials, and disciplined milestone tracking from initial enquiry through final key handover.
        </p>
        <div className="mt-6 grid grid-cols-2 sm:grid-cols-4 gap-4">
          {['House Planning', '2D & 3D Design', 'Turnkey Villas', 'Commercial Builds'].map((pill) => (
            <div key={pill} className="bg-white rounded-xl px-3 py-2.5 text-center text-xs font-semibold border border-stone-200">
              {pill}
            </div>
          ))}
        </div>
      </div>
    </div>
  </div>
);

export const ServicesPage: React.FC = () => {
  const { data: services = [], isLoading } = useQuery({
    queryKey: ['public-services'],
    queryFn: async () => (await api.get('/public/services')).data,
  });

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-20">
      <div className="max-w-2xl mb-12">
        <span className="text-xs font-bold uppercase tracking-[0.22em] text-gold-dark">Our Expertise</span>
        <h1 className="font-serif text-5xl font-semibold mt-2">Architectural &amp; Construction Services</h1>
        <p className="text-stone-600 mt-3">End-to-end capabilities covering planning, 2D/3D design, structural engineering, interiors, turnkey builds, and renovations.</p>
      </div>
      {isLoading ? (
        <div className="text-stone-500">Loading services...</div>
      ) : (
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
          {services.map((svc: any) => (
            <Link key={svc.id} to={`/services/${svc.slug}`} className="luxury-card overflow-hidden flex flex-col group">
              <div className="h-48 bg-stone-200 overflow-hidden">
                <img src={svc.imageUrl} alt={svc.title} className="w-full h-full object-cover group-hover:scale-105 transition-transform duration-500" />
              </div>
              <div className="p-6 flex-1 flex flex-col">
                <span className="text-[11px] font-bold uppercase tracking-wider text-gold-dark">{svc.category}</span>
                <h2 className="font-serif text-2xl font-semibold mt-1">{svc.title}</h2>
                <p className="text-sm text-stone-600 mt-2 flex-1">{svc.shortDescription}</p>
                <div className="mt-4 pt-3 border-t border-stone-100 flex justify-between text-xs font-semibold">
                  <span className="text-stone-500">{svc.startingPriceLabel}</span>
                  <span className="text-gold-dark inline-flex items-center gap-1">Details <ArrowRight className="w-3.5 h-3.5" /></span>
                </div>
              </div>
            </Link>
          ))}
        </div>
      )}
    </div>
  );
};

export const ServiceDetailPage: React.FC = () => {
  const { slug } = useParams();
  const { data: svc, isLoading } = useQuery({
    queryKey: ['public-service', slug],
    queryFn: async () => (await api.get(`/public/services/${slug}`)).data,
  });

  if (isLoading) return <div className="max-w-5xl mx-auto p-16 text-stone-500">Loading service...</div>;
  if (!svc) return <div className="max-w-5xl mx-auto p-16">Service not found.</div>;

  return (
    <div className="max-w-5xl mx-auto px-4 sm:px-6 lg:px-8 py-16">
      <Link to="/services" className="inline-flex items-center gap-1.5 text-sm text-stone-600 hover:text-gold-dark mb-6">
        <ArrowLeft className="w-4 h-4" /> Back to All Services
      </Link>
      <div className="rounded-3xl overflow-hidden shadow-lg bg-white border border-stone-200">
        <img src={svc.imageUrl} alt={svc.title} className="w-full h-80 object-cover" />
        <div className="p-8 sm:p-12">
          <span className="text-xs font-bold uppercase tracking-[0.22em] text-gold-dark">{svc.category}</span>
          <h1 className="font-serif text-4xl sm:text-5xl font-semibold mt-2">{svc.title}</h1>
          <div className="mt-3 inline-block px-3.5 py-1 rounded-full bg-sand text-xs font-semibold text-charcoal">
            Indicative Pricing: {svc.startingPriceLabel || 'Custom BOQ Estimate'}
          </div>
          <p className="mt-6 text-stone-700 leading-relaxed text-base">{svc.fullDescription}</p>
          <div className="mt-8 grid grid-cols-1 sm:grid-cols-2 gap-3 text-sm text-stone-700">
            {['Dedicated Architect & Structural Engineer', 'Itemized BigDecimal BOQ Quotation', '22-Stage Digital Milestone Tracking', 'IS-Standard Material Quality Assurance'].map((f) => (
              <div key={f} className="flex items-center gap-2"><CheckCircle2 className="w-4 h-4 text-gold-dark" /> {f}</div>
            ))}
          </div>
          <div className="mt-10 flex flex-wrap gap-4">
            <Link to={`/contact?service=${encodeURIComponent(svc.title)}`} className="btn-gold">
              Request Quote for {svc.title}
            </Link>
            <Link to="/projects" className="btn-outline-gold">View Related Projects</Link>
          </div>
        </div>
      </div>
    </div>
  );
};

export const ProjectsPage: React.FC = () => {
  const [category, setCategory] = useState('ALL');
  const [search, setSearch] = useState('');

  const { data: projects = [] } = useQuery({
    queryKey: ['public-projects', category, search],
    queryFn: async () => (await api.get('/public/projects', { params: { category: category === 'ALL' ? undefined : category, search: search || undefined } })).data,
  });

  const categories = ['ALL', 'Residential', 'Commercial', 'Interior Design', 'Turnkey'];

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-20">
      <div className="flex flex-col md:flex-row md:items-end justify-between gap-4 mb-10">
        <div>
          <span className="text-xs font-bold uppercase tracking-[0.22em] text-gold-dark">Portfolio</span>
          <h1 className="font-serif text-5xl font-semibold mt-2">Our Signature Projects</h1>
        </div>
        <div className="relative w-full md:w-72">
          <Search className="w-4 h-4 text-stone-400 absolute left-3.5 top-3" />
          <input
            className="input-field pl-10"
            placeholder="Search by project or location..."
            value={search}
            onChange={(e) => setSearch(e.target.value)}
          />
        </div>
      </div>

      <div className="flex flex-wrap gap-2 mb-10">
        {categories.map((c) => (
          <button
            key={c}
            onClick={() => setCategory(c)}
            className={`px-4 py-2 rounded-full text-xs font-semibold uppercase tracking-wider transition-all ${
              category === c ? 'bg-charcoal text-gold' : 'bg-white border border-stone-200 text-stone-600 hover:border-gold'
            }`}
          >
            {c}
          </button>
        ))}
      </div>

      <div className="grid grid-cols-1 md:grid-cols-2 gap-8">
        {projects.map((p: any) => (
          <Link key={p.id} to={`/projects/${p.slug}`} className="luxury-card overflow-hidden group">
            <div className="aspect-[16/10] overflow-hidden bg-stone-200">
              <img src={p.coverImageUrl} alt={p.title} className="w-full h-full object-cover group-hover:scale-105 transition-transform duration-500" />
            </div>
            <div className="p-6">
              <div className="flex justify-between text-xs uppercase tracking-wider font-semibold text-gold-dark">
                <span>{p.category}</span>
                <span>{p.projectStatus}</span>
              </div>
              <h2 className="font-serif text-2xl font-semibold mt-1">{p.title}</h2>
              <div className="flex gap-4 text-xs text-stone-500 mt-2">
                <span className="inline-flex items-center gap-1"><MapPin className="w-3.5 h-3.5 text-gold-dark" /> {p.location}</span>
                {p.areaSqft && <span className="inline-flex items-center gap-1"><Ruler className="w-3.5 h-3.5 text-gold-dark" /> {p.areaSqft}</span>}
              </div>
              <p className="text-sm text-stone-600 mt-3 line-clamp-2">{p.description}</p>
            </div>
          </Link>
        ))}
      </div>
    </div>
  );
};

export const ProjectDetailPage: React.FC = () => {
  const { id } = useParams();
  const { data: proj, isLoading } = useQuery({
    queryKey: ['public-project', id],
    queryFn: async () => (await api.get(`/public/projects/${id}`)).data,
  });

  if (isLoading) return <div className="max-w-5xl mx-auto p-16 text-stone-500">Loading project...</div>;
  if (!proj) return <div className="max-w-5xl mx-auto p-16">Project not found.</div>;

  return (
    <div className="max-w-6xl mx-auto px-4 sm:px-6 lg:px-8 py-16">
      <Link to="/projects" className="inline-flex items-center gap-1.5 text-sm text-stone-600 hover:text-gold-dark mb-6">
        <ArrowLeft className="w-4 h-4" /> Back to Portfolio
      </Link>
      <img src={proj.coverImageUrl} alt={proj.title} className="w-full h-[420px] object-cover rounded-3xl shadow-lg" />
      <div className="mt-8 grid grid-cols-1 lg:grid-cols-3 gap-8">
        <div className="lg:col-span-2">
          <span className="text-xs font-bold uppercase tracking-[0.22em] text-gold-dark">{proj.category} • {proj.projectStatus}</span>
          <h1 className="font-serif text-4xl sm:text-5xl font-semibold mt-2">{proj.title}</h1>
          <p className="mt-4 text-stone-700 leading-relaxed">{proj.description}</p>
          {proj.highlights && (
            <div className="mt-6 flex flex-wrap gap-2">
              {proj.highlights.split('|').map((h: string) => (
                <span key={h} className="px-3.5 py-1.5 rounded-full bg-sand text-xs font-semibold text-charcoal">{h.trim()}</span>
              ))}
            </div>
          )}

          {(proj.beforeImageUrl || proj.afterImageUrl || proj.render3dUrl) && (
            <div className="mt-10 grid grid-cols-1 sm:grid-cols-2 gap-4">
              {proj.beforeImageUrl && (
                <div>
                  <div className="text-xs font-bold uppercase tracking-wider text-stone-500 mb-2">Before / Site Stage</div>
                  <img src={proj.beforeImageUrl} alt="Before" className="rounded-xl h-56 w-full object-cover" />
                </div>
              )}
              {proj.afterImageUrl && (
                <div>
                  <div className="text-xs font-bold uppercase tracking-wider text-gold-dark mb-2">After / Completed</div>
                  <img src={proj.afterImageUrl} alt="After" className="rounded-xl h-56 w-full object-cover" />
                </div>
              )}
            </div>
          )}
        </div>

        <div className="luxury-card p-6 h-fit">
          <h3 className="font-serif text-2xl font-semibold mb-4">Project Specifications</h3>
          <dl className="space-y-3 text-sm">
            <div className="flex justify-between"><dt className="text-stone-500">Location</dt><dd className="font-medium">{proj.location}</dd></div>
            <div className="flex justify-between"><dt className="text-stone-500">Built-up Area</dt><dd className="font-medium">{proj.areaSqft || 'Custom'}</dd></div>
            <div className="flex justify-between"><dt className="text-stone-500">Status</dt><dd className="font-medium">{proj.projectStatus}</dd></div>
            {proj.completionDate && <div className="flex justify-between"><dt className="text-stone-500">Target / Completed</dt><dd className="font-medium">{proj.completionDate}</dd></div>}
          </dl>
          <Link to={`/contact?service=${encodeURIComponent(proj.category)}`} className="btn-gold w-full mt-6">
            Build Similar Project
          </Link>
        </div>
      </div>
    </div>
  );
};

export const GalleryPage: React.FC = () => {
  const { data: projects = [] } = useQuery({
    queryKey: ['public-projects'],
    queryFn: async () => (await api.get('/public/projects')).data,
  });

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-20">
      <span className="text-xs font-bold uppercase tracking-[0.22em] text-gold-dark">Architectural Visuals</span>
      <h1 className="font-serif text-5xl font-semibold mt-2 mb-10">Gallery &amp; 3D Renders</h1>
      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-6">
        {projects.map((p: any) => (
          <Link key={p.id} to={`/projects/${p.slug}`} className="group rounded-2xl overflow-hidden shadow-sm border border-stone-200 bg-white">
            <div className="aspect-[4/3] overflow-hidden">
              <img src={p.coverImageUrl} alt={p.title} className="w-full h-full object-cover group-hover:scale-105 transition-transform duration-500" />
            </div>
            <div className="p-4">
              <div className="font-serif text-xl font-semibold">{p.title}</div>
              <div className="text-xs text-stone-500">{p.category} • {p.location}</div>
            </div>
          </Link>
        ))}
      </div>
    </div>
  );
};

export const TeamPage: React.FC = () => {
  const { data: team = [] } = useQuery({
    queryKey: ['public-team'],
    queryFn: async () => (await api.get('/public/team')).data,
  });

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-20">
      <span className="text-xs font-bold uppercase tracking-[0.22em] text-gold-dark">People Behind The Craft</span>
      <h1 className="font-serif text-5xl font-semibold mt-2 mb-12">Leadership &amp; Engineering Team</h1>

      <div className="mb-14 bg-charcoal text-white rounded-3xl p-8 sm:p-10 grid grid-cols-1 md:grid-cols-12 gap-8 items-center">
        <div className="md:col-span-4">
          <img src="/images/founder.jpg" alt="Founder & Managing Director" className="rounded-2xl w-full aspect-[4/4.2] object-cover object-top border border-gold/40" />
        </div>
        <div className="md:col-span-8">
          <div className="text-xs uppercase tracking-[0.22em] text-gold font-semibold">Founder &amp; Managing Director</div>
          <h2 className="font-serif text-4xl font-semibold mt-2">Principal Leadership — SB Constructions</h2>
          <p className="text-stone-300 mt-4 leading-relaxed">
            Leading our multidisciplinary practice of architects, civil engineers, interior designers, and project managers with an unwavering focus on architectural beauty, structural safety, and on-schedule delivery.
          </p>
        </div>
      </div>

      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-6">
        {team.map((m: any, idx: number) => (
          <div key={idx} className="luxury-card overflow-hidden">
            <div className="h-64 bg-stone-200 overflow-hidden">
              <img
                src={m.profileImageUrl || 'https://images.unsplash.com/photo-1560250097-0b93528c311a?w=500&q=80'}
                alt={m.fullName}
                className="w-full h-full object-cover object-top"
              />
            </div>
            <div className="p-5">
              <div className="text-xs uppercase tracking-wider text-gold-dark font-semibold">{m.designation}</div>
              <h3 className="font-serif text-2xl font-semibold mt-0.5">{m.fullName}</h3>
              <div className="text-xs text-stone-500 mt-1">{m.department}</div>
            </div>
          </div>
        ))}
      </div>
    </div>
  );
};

export const TestimonialsPage: React.FC = () => {
  const { data: testimonials = [] } = useQuery({
    queryKey: ['public-testimonials'],
    queryFn: async () => (await api.get('/public/testimonials')).data,
  });
  return (
    <div className="max-w-6xl mx-auto px-4 sm:px-6 lg:px-8 py-20">
      <span className="text-xs font-bold uppercase tracking-[0.22em] text-gold-dark">Client Stories</span>
      <h1 className="font-serif text-5xl font-semibold mt-2 mb-12">What Our Clients Say</h1>
      <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
        {testimonials.map((t: any) => (
          <div key={t.id} className="luxury-card p-8">
            <div className="flex gap-1 text-gold mb-3">
              {Array.from({ length: t.rating || 5 }).map((_, i) => <Star key={i} className="w-4 h-4 fill-current" />)}
            </div>
            <p className="text-stone-700 leading-relaxed">“{t.quote}”</p>
            <div className="mt-5 font-semibold text-charcoal">{t.clientName}</div>
            <div className="text-xs text-stone-500">{t.projectTitle} • {t.location}</div>
          </div>
        ))}
      </div>
    </div>
  );
};

export const ContactPage: React.FC = () => {
  const [form, setForm] = useState({
    fullName: '', email: '', phone: '', serviceType: 'Turnkey Home Solutions',
    projectLocation: '', estimatedBudget: '', message: '',
  });
  const [submittedCode, setSubmittedCode] = useState('');
  const [error, setError] = useState('');
  const [submitting, setSubmitting] = useState(false);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError('');
    setSubmitting(true);
    try {
      const { data } = await api.post('/public/enquiries', form);
      setSubmittedCode(data.enquiryCode);
      setForm({ fullName: '', email: '', phone: '', serviceType: 'Turnkey Home Solutions', projectLocation: '', estimatedBudget: '', message: '' });
    } catch (err: any) {
      setError(err.response?.data?.message || 'Unable to submit enquiry. Please check all fields.');
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-20 grid grid-cols-1 lg:grid-cols-12 gap-12">
      <div className="lg:col-span-5">
        <span className="text-xs font-bold uppercase tracking-[0.22em] text-gold-dark">Get In Touch</span>
        <h1 className="font-serif text-5xl font-semibold mt-2">Start Your Architectural Conversation</h1>
        <p className="text-stone-600 mt-4 leading-relaxed">
          Tell us about your plot, renovation, or commercial project. Our senior architect and estimation team will reach out within 24 hours.
        </p>
        <div className="mt-8 space-y-4 text-sm">
          <div className="flex items-center gap-3"><Phone className="w-5 h-5 text-gold-dark" /> +91 91006 35772</div>
          <div className="flex items-center gap-3"><Mail className="w-5 h-5 text-gold-dark" /> contact@sbconstructions.in</div>
          <div className="flex items-center gap-3"><MapPin className="w-5 h-5 text-gold-dark" /> Gajuwaka, Vadlapudi, Visakhapatnam, Andhra Pradesh</div>
        </div>
        <a
          href={`https://wa.me/${import.meta.env.VITE_WHATSAPP_NUMBER || '919100635772'}`}
          target="_blank"
          rel="noreferrer"
          className="mt-8 inline-flex items-center gap-2 px-5 py-3 rounded-lg bg-emerald-600 text-white text-sm font-semibold hover:bg-emerald-700"
        >
          <MessageCircle className="w-4 h-4" /> Direct WhatsApp Enquiry
        </a>
      </div>

      <div className="lg:col-span-7 luxury-card p-8">
        {submittedCode && (
          <div className="mb-6 rounded-xl bg-emerald-50 border border-emerald-200 p-4 text-sm text-emerald-800">
            Thank you! Your enquiry <strong>{submittedCode}</strong> has been logged directly into our CRM. Our team will contact you shortly.
          </div>
        )}
        {error && <div className="mb-4 rounded-xl bg-red-50 border border-red-200 p-3 text-sm text-red-700">{error}</div>}

        <form onSubmit={handleSubmit} className="space-y-4">
          <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
            <div>
              <label className="block text-xs font-semibold uppercase tracking-wider text-stone-600 mb-1">Full Name *</label>
              <input className="input-field" required value={form.fullName} onChange={(e) => setForm({ ...form, fullName: e.target.value })} />
            </div>
            <div>
              <label className="block text-xs font-semibold uppercase tracking-wider text-stone-600 mb-1">Phone *</label>
              <input className="input-field" required value={form.phone} onChange={(e) => setForm({ ...form, phone: e.target.value })} />
            </div>
          </div>
          <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
            <div>
              <label className="block text-xs font-semibold uppercase tracking-wider text-stone-600 mb-1">Email *</label>
              <input className="input-field" type="email" required value={form.email} onChange={(e) => setForm({ ...form, email: e.target.value })} />
            </div>
            <div>
              <label className="block text-xs font-semibold uppercase tracking-wider text-stone-600 mb-1">Service Category</label>
              <select className="input-field" value={form.serviceType} onChange={(e) => setForm({ ...form, serviceType: e.target.value })}>
                {['Turnkey Home Solutions', 'Architectural House Planning', '2D Floor Plans', '3D Elevation Design', 'Residential Construction', 'Commercial Construction', 'Luxury Interior Design', 'Renovation & Remodeling', 'Structural Engineering'].map((s) => (
                  <option key={s}>{s}</option>
                ))}
              </select>
            </div>
          </div>
          <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
            <div>
              <label className="block text-xs font-semibold uppercase tracking-wider text-stone-600 mb-1">Site Location</label>
              <input className="input-field" placeholder="e.g., Gajuwaka, Visakhapatnam" value={form.projectLocation} onChange={(e) => setForm({ ...form, projectLocation: e.target.value })} />
            </div>
            <div>
              <label className="block text-xs font-semibold uppercase tracking-wider text-stone-600 mb-1">Estimated Budget</label>
              <input className="input-field" placeholder="e.g., INR 80L - 1.5Cr" value={form.estimatedBudget} onChange={(e) => setForm({ ...form, estimatedBudget: e.target.value })} />
            </div>
          </div>
          <div>
            <label className="block text-xs font-semibold uppercase tracking-wider text-stone-600 mb-1">Project Requirements *</label>
            <textarea className="input-field" rows={4} required placeholder="Plot size, floors, timeline, and special requirements..." value={form.message} onChange={(e) => setForm({ ...form, message: e.target.value })} />
          </div>
          <button type="submit" disabled={submitting} className="btn-gold w-full">
            {submitting ? 'Submitting Enquiry...' : 'Submit Consultation Request'}
          </button>
        </form>
      </div>
    </div>
  );
};

export const FaqPage: React.FC = () => {
  const [open, setOpen] = useState<number | null>(0);
  const faqs = [
    { q: 'How does SB Constructions ensure transparent pricing?', a: 'Every project starts with an itemized BOQ quotation detailing services, materials, labour, discounts, and GST, shared as a downloadable PDF in your Customer Portal for formal approval.' },
    { q: 'Can I track construction progress online?', a: 'Yes. Every active project follows our 22-stage lifecycle inside your private Customer Portal with milestone progress percentages, site photos, approved architectural drawings, and payment ledger.' },
    { q: 'Do you handle both architectural planning and full turnkey execution?', a: 'Yes — from Vastu-compliant house planning, 2D working drawings, and 3D elevations to structural construction, luxury interiors, and final key handover.' },
    { q: 'Is my architectural blueprint and financial data kept private?', a: 'Absolutely. All architectural files are stored privately and protected by server-side JWT authorization so only you and authorized SB Constructions administrators can access them.' },
  ];
  return (
    <div className="max-w-4xl mx-auto px-4 sm:px-6 lg:px-8 py-20">
      <h1 className="font-serif text-5xl font-semibold mb-10">Frequently Asked Questions</h1>
      <div className="space-y-3">
        {faqs.map((f, i) => (
          <div key={i} className="luxury-card p-5">
            <button onClick={() => setOpen(open === i ? null : i)} className="w-full flex justify-between items-center text-left font-semibold text-charcoal">
              <span>{f.q}</span>
              <ChevronDown className={`w-5 h-5 text-gold-dark transition-transform ${open === i ? 'rotate-180' : ''}`} />
            </button>
            {open === i && <p className="mt-3 text-sm text-stone-600 leading-relaxed">{f.a}</p>}
          </div>
        ))}
      </div>
    </div>
  );
};

export const LegalPage: React.FC<{ title: string }> = ({ title }) => (
  <div className="max-w-4xl mx-auto px-4 sm:px-6 lg:px-8 py-20">
    <h1 className="font-serif text-5xl font-semibold mb-6">{title}</h1>
    <div className="luxury-card p-8 space-y-4 text-sm text-stone-600 leading-relaxed">
      <p>SB Constructions protects client confidentiality, architectural blueprints, and financial records through encrypted transport (HTTPS), role-based access control, and strict customer data isolation.</p>
      <p>All quotations, construction timelines, and structural specifications are governed by the executed bilateral construction contract and itemized Bill of Quantities (BOQ).</p>
    </div>
  </div>
);
