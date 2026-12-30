import React from 'react';
import { Link } from 'react-router-dom';
import { useQuery } from '@tanstack/react-query';
import {
  ArrowRight, Award, CheckCircle2, Compass, ShieldCheck, Layers,
  Sparkles, Star, Quote, MapPin, Ruler, Building2, MessageCircle
} from 'lucide-react';
import api from '../api/client';

export const HomePage: React.FC = () => {
  const { data: services = [] } = useQuery({
    queryKey: ['public-services'],
    queryFn: async () => (await api.get('/public/services')).data,
  });

  const { data: projects = [] } = useQuery({
    queryKey: ['public-projects'],
    queryFn: async () => (await api.get('/public/projects')).data,
  });

  const { data: testimonials = [] } = useQuery({
    queryKey: ['public-testimonials'],
    queryFn: async () => (await api.get('/public/testimonials')).data,
  });

  const { data: settings = {} } = useQuery({
    queryKey: ['public-settings'],
    queryFn: async () => (await api.get('/public/settings')).data,
  });

  const processSteps = [
    { step: '01', title: 'Consultation & Site Audit', desc: 'Soil evaluation, Vastu alignment, plot analysis, and budget scoping.' },
    { step: '02', title: '2D Plans & 3D Elevation', desc: 'Precision CAD working drawings and photorealistic 3D architectural visualization.' },
    { step: '03', title: 'Transparent BOQ & Quote', desc: 'Itemized material, structural, and labour quotations with GST clarity.' },
    { step: '04', title: 'Engineered Execution', desc: '22-stage monitored construction tracked live in your digital Customer Portal.' },
    { step: '05', title: 'Luxury Interiors & QA', desc: 'Bespoke finishing, acoustic ceilings, MEP validation, and 150-point quality audit.' },
    { step: '06', title: 'Timely Key Handover', desc: 'Complete structural documentation, warranties, and seamless handover.' },
  ];

  return (
    <div>
      {/* HERO BANNER */}
      <section className="relative min-h-[84vh] flex items-center bg-charcoal text-white overflow-hidden">
        <img
          src="https://images.unsplash.com/photo-1600585154340-be6161a56a0c?w=1800&q=85"
          alt="SB Constructions Luxury Residence"
          className="absolute inset-0 w-full h-full object-cover opacity-40"
        />
        <div className="absolute inset-0 bg-gradient-to-r from-charcoal via-charcoal/85 to-charcoal/30" />

        <div className="relative max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-24">
          <div className="max-w-3xl">
            <div className="inline-flex items-center gap-2 px-4 py-1.5 rounded-full border border-gold/40 bg-gold/10 text-gold text-xs uppercase tracking-[0.22em] font-semibold mb-6">
              <Sparkles className="w-3.5 h-3.5" /> Bespoke Architecture &amp; Turnkey Construction
            </div>
            <h1 className="font-serif text-5xl sm:text-6xl lg:text-7xl font-semibold leading-[1.06] tracking-tight text-white">
              Crafting Timeless <span className="text-gold italic">Architectural</span> Landmarks.
            </h1>
            <p className="mt-6 text-lg text-stone-300 leading-relaxed max-w-2xl">
              From Vastu-compliant house planning, 2D blueprints, and photorealistic 3D elevations to turnkey residential &amp; commercial construction — delivered with complete real-time portal transparency.
            </p>
            <div className="mt-10 flex flex-wrap gap-4">
              <Link to="/contact" className="btn-gold">
                Request Project Estimate <ArrowRight className="w-4 h-4" />
              </Link>
              <Link to="/projects" className="btn-outline-gold !text-white !border-white/30 hover:!bg-white hover:!text-charcoal">
                Explore Portfolio
              </Link>
              <Link to="/login" className="inline-flex items-center gap-2 px-5 py-3 text-sm font-medium text-gold hover:text-gold-light">
                Client Tracking Portal →
              </Link>
            </div>
          </div>
        </div>
      </section>

      {/* ACHIEVEMENTS STRIP */}
      <section className="bg-obsidian text-white border-y border-white/10">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-10 grid grid-cols-2 md:grid-cols-4 gap-8 text-center">
          {[
            { num: '150+', label: 'Luxury Homes & Landmarks' },
            { num: '12+', label: 'Years Structural Excellence' },
            { num: '22-Stage', label: 'Tracked Construction Workflow' },
            { num: '100%', label: 'Transparent BOQ & On-Time Delivery' },
          ].map((stat) => (
            <div key={stat.label}>
              <div className="font-serif text-4xl font-bold text-gold">{stat.num}</div>
              <div className="text-xs uppercase tracking-widest text-stone-400 mt-1.5">{stat.label}</div>
            </div>
          ))}
        </div>
      </section>

      {/* FOUNDER & MANAGING DIRECTOR SPOTLIGHT (USES UPLOADED OWNER IMAGE) */}
      <section className="py-24 bg-sand/60 border-b border-stone-200/80">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
          <div className="grid grid-cols-1 lg:grid-cols-12 gap-12 lg:gap-16 items-center">
            <div className="lg:col-span-5 relative">
              <div className="relative mx-auto max-w-md">
                <div className="absolute -inset-3 rounded-2xl border-2 border-gold/50 translate-x-3 translate-y-3 pointer-events-none" />
                <div className="relative overflow-hidden rounded-2xl shadow-2xl bg-charcoal aspect-[4/4.3]">
                  <img
                    src="/images/founder.jpg"
                    alt="Founder & Managing Director — SB Constructions"
                    className="w-full h-full object-cover object-top"
                  />
                  <div className="absolute inset-x-0 bottom-0 bg-gradient-to-t from-charcoal via-charcoal/80 to-transparent p-6">
                    <div className="text-xs uppercase tracking-[0.22em] text-gold font-semibold">
                      Founder &amp; Managing Director
                    </div>
                    <div className="font-serif text-2xl text-white font-semibold mt-0.5">
                      SB CONSTRUCTIONS
                    </div>
                  </div>
                </div>
              </div>
            </div>

            <div className="lg:col-span-7">
              <span className="text-xs font-bold uppercase tracking-[0.24em] text-gold-dark">
                Leadership &amp; Architectural Vision
              </span>
              <h2 className="font-serif text-4xl sm:text-5xl font-semibold text-charcoal mt-3 leading-tight">
                Precision Engineering Meets Uncompromising Luxury.
              </h2>

              <div className="mt-6 pl-5 border-l-2 border-gold">
                <p className="font-serif text-xl sm:text-2xl italic text-stone-700 leading-relaxed">
                  “{settings.founderQuote || 'Every landmark begins with disciplined structural engineering, timeless architectural proportion, and complete transparency with the families and enterprises who trust us.'}”
                </p>
              </div>

              <p className="mt-6 text-stone-600 leading-relaxed">
                Under direct executive oversight, SB Constructions unites in-house architects, structural engineers, interior designers, and site execution leads under a single accountable roof. Clients review 2D plans, approve 3D elevations, track every construction milestone, and audit every rupee through our unified digital platform.
              </p>

              <div className="mt-8 grid grid-cols-1 sm:grid-cols-3 gap-4">
                {[
                  { icon: ShieldCheck, title: 'Direct Oversight', sub: 'Principal-led quality sign-offs' },
                  { icon: Compass, title: 'Bespoke Design', sub: 'Vastu + modern luxury aesthetics' },
                  { icon: Award, title: '10-Yr Warranty', sub: 'IS-certified structural assurance' },
                ].map(({ icon: Icon, title, sub }) => (
                  <div key={title} className="bg-white/90 border border-stone-200 rounded-xl p-4">
                    <Icon className="w-5 h-5 text-gold-dark mb-2" />
                    <div className="font-semibold text-sm text-charcoal">{title}</div>
                    <div className="text-xs text-stone-500 mt-0.5">{sub}</div>
                  </div>
                ))}
              </div>

              <div className="mt-8 flex flex-wrap gap-4">
                <Link to="/contact" className="btn-dark">
                  Schedule Executive Consultation <ArrowRight className="w-4 h-4" />
                </Link>
                <Link to="/about" className="btn-outline-gold">
                  Our Story &amp; Credentials
                </Link>
              </div>
            </div>
          </div>
        </div>
      </section>

      {/* SERVICES PREVIEW */}
      <section className="py-24 max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        <div className="flex flex-col md:flex-row md:items-end justify-between gap-4 mb-12">
          <div>
            <span className="text-xs font-bold uppercase tracking-[0.22em] text-gold-dark">Complete Home &amp; Commercial Solutions</span>
            <h2 className="font-serif text-4xl sm:text-5xl font-semibold mt-2">Our Architectural Services</h2>
          </div>
          <Link to="/services" className="text-sm font-semibold text-gold-dark hover:text-charcoal inline-flex items-center gap-1.5">
            View All {services.length || 12} Services <ArrowRight className="w-4 h-4" />
          </Link>
        </div>

        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
          {services.slice(0, 6).map((svc: any) => (
            <Link key={svc.id} to={`/services/${svc.slug}`} className="luxury-card overflow-hidden group flex flex-col">
              <div className="h-48 overflow-hidden bg-stone-200 relative">
                <img
                  src={svc.imageUrl || 'https://images.unsplash.com/photo-1600585154340-be6161a56a0c?w=800&q=80'}
                  alt={svc.title}
                  className="w-full h-full object-cover group-hover:scale-105 transition-transform duration-500"
                />
                <span className="absolute top-3 left-3 bg-charcoal/85 text-gold text-[11px] uppercase tracking-wider font-semibold px-3 py-1 rounded-full">
                  {svc.category}
                </span>
              </div>
              <div className="p-6 flex-1 flex flex-col">
                <h3 className="font-serif text-2xl font-semibold text-charcoal group-hover:text-gold-dark transition-colors">
                  {svc.title}
                </h3>
                <p className="text-sm text-stone-600 mt-2 flex-1">{svc.shortDescription}</p>
                <div className="mt-4 pt-4 border-t border-stone-100 flex items-center justify-between text-xs font-semibold">
                  <span className="text-stone-500">{svc.startingPriceLabel || 'Custom Estimate'}</span>
                  <span className="text-gold-dark inline-flex items-center gap-1">Explore <ArrowRight className="w-3.5 h-3.5" /></span>
                </div>
              </div>
            </Link>
          ))}
        </div>
      </section>

      {/* FEATURED PROJECTS */}
      <section className="py-24 bg-charcoal text-white">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
          <div className="flex flex-col md:flex-row md:items-end justify-between gap-4 mb-12">
            <div>
              <span className="text-xs font-bold uppercase tracking-[0.22em] text-gold">Curated Portfolio</span>
              <h2 className="font-serif text-4xl sm:text-5xl font-semibold mt-2 text-white">Signature Projects</h2>
            </div>
            <Link to="/projects" className="text-sm font-semibold text-gold hover:text-gold-light inline-flex items-center gap-1.5">
              Browse Full Portfolio <ArrowRight className="w-4 h-4" />
            </Link>
          </div>

          <div className="grid grid-cols-1 md:grid-cols-2 gap-8">
            {projects.slice(0, 4).map((proj: any) => (
              <Link
                key={proj.id}
                to={`/projects/${proj.slug}`}
                className="group relative rounded-2xl overflow-hidden bg-obsidian border border-white/10 hover:border-gold/50 transition-all"
              >
                <div className="aspect-[16/10] overflow-hidden">
                  <img
                    src={proj.coverImageUrl}
                    alt={proj.title}
                    className="w-full h-full object-cover group-hover:scale-105 transition-transform duration-700"
                  />
                </div>
                <div className="p-6">
                  <div className="flex items-center justify-between text-xs text-gold uppercase tracking-wider font-semibold">
                    <span>{proj.category}</span>
                    <span>{proj.projectStatus}</span>
                  </div>
                  <h3 className="font-serif text-2xl font-semibold text-white mt-2 group-hover:text-gold transition-colors">
                    {proj.title}
                  </h3>
                  <div className="mt-2 flex items-center gap-4 text-xs text-stone-400">
                    <span className="inline-flex items-center gap-1"><MapPin className="w-3.5 h-3.5 text-gold" /> {proj.location}</span>
                    {proj.areaSqft && <span className="inline-flex items-center gap-1"><Ruler className="w-3.5 h-3.5 text-gold" /> {proj.areaSqft}</span>}
                  </div>
                  <p className="text-sm text-stone-300 mt-3 line-clamp-2">{proj.description}</p>
                </div>
              </Link>
            ))}
          </div>
        </div>
      </section>

      {/* WHY CHOOSE US & WORKING PROCESS */}
      <section className="py-24 max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        <div className="text-center max-w-2xl mx-auto mb-16">
          <span className="text-xs font-bold uppercase tracking-[0.22em] text-gold-dark">Engineered Discipline</span>
          <h2 className="font-serif text-4xl sm:text-5xl font-semibold mt-2">How We Deliver Every Landmark</h2>
          <p className="text-stone-600 mt-3">
            A structured 22-stage lifecycle distilled into six transparent client phases, backed by live digital tracking.
          </p>
        </div>

        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
          {processSteps.map((s) => (
            <div key={s.step} className="luxury-card p-7">
              <div className="font-serif text-4xl font-bold text-gold/70">{s.step}</div>
              <h3 className="font-serif text-2xl font-semibold mt-2">{s.title}</h3>
              <p className="text-sm text-stone-600 mt-2 leading-relaxed">{s.desc}</p>
            </div>
          ))}
        </div>
      </section>

      {/* TESTIMONIALS */}
      <section className="py-20 bg-sand/70 border-y border-stone-200">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
          <div className="text-center max-w-xl mx-auto mb-12">
            <span className="text-xs font-bold uppercase tracking-[0.22em] text-gold-dark">Client Voices</span>
            <h2 className="font-serif text-4xl font-semibold mt-2">Trusted by Discerning Homeowners</h2>
          </div>

          <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
            {testimonials.slice(0, 3).map((t: any) => (
              <div key={t.id} className="bg-white rounded-2xl p-7 border border-stone-200 shadow-sm flex flex-col">
                <Quote className="w-8 h-8 text-gold/40 mb-3" />
                <p className="text-sm text-stone-700 leading-relaxed flex-1">“{t.quote}”</p>
                <div className="mt-5 pt-4 border-t border-stone-100">
                  <div className="flex gap-0.5 text-gold mb-1.5">
                    {Array.from({ length: t.rating || 5 }).map((_, i) => <Star key={i} className="w-3.5 h-3.5 fill-current" />)}
                  </div>
                  <div className="font-semibold text-sm text-charcoal">{t.clientName}</div>
                  <div className="text-xs text-stone-500">{t.projectTitle} • {t.location}</div>
                </div>
              </div>
            ))}
          </div>
        </div>
      </section>

      {/* FINAL CTA */}
      <section className="py-20 max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        <div className="rounded-3xl bg-charcoal text-white p-10 sm:p-16 flex flex-col lg:flex-row items-center justify-between gap-8 relative overflow-hidden">
          <div className="max-w-xl relative z-10">
            <span className="text-xs uppercase tracking-[0.22em] text-gold font-semibold">Start Your Project</span>
            <h2 className="font-serif text-4xl sm:text-5xl font-semibold mt-2">Ready to Design &amp; Build Your Dream Space?</h2>
            <p className="text-stone-300 mt-3 text-sm sm:text-base">
              Share your plot dimensions or project vision to receive an architectural consultation and itemized BOQ estimate.
            </p>
          </div>
          <div className="flex flex-wrap gap-4 relative z-10">
            <Link to="/contact" className="btn-gold">Request Free Consultation</Link>
            <a
              href={`https://wa.me/${import.meta.env.VITE_WHATSAPP_NUMBER || '919000524501'}`}
              target="_blank"
              rel="noreferrer"
              className="btn-outline-gold !text-white !border-white/30 hover:!bg-emerald-600 hover:!border-emerald-600"
            >
              <MessageCircle className="w-4 h-4" /> WhatsApp Now
            </a>
          </div>
        </div>
      </section>
    </div>
  );
};
