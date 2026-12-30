import React, { useState } from 'react';
import { Link, NavLink, Outlet } from 'react-router-dom';
import { Menu, X, Phone, MessageCircle, Building2, ArrowUpRight } from 'lucide-react';
import { useAuth } from '../context/AuthContext';

export const PublicLayout: React.FC = () => {
  const { isAuthenticated, isAdmin } = useAuth();
  const [mobileOpen, setMobileOpen] = useState(false);
  const whatsappNumber = import.meta.env.VITE_WHATSAPP_NUMBER || '919000524501';

  const navItems = [
    { to: '/', label: 'Home' },
    { to: '/about', label: 'About' },
    { to: '/services', label: 'Services' },
    { to: '/projects', label: 'Projects' },
    { to: '/gallery', label: 'Gallery' },
    { to: '/team', label: 'Our Team' },
    { to: '/contact', label: 'Contact' },
  ];

  return (
    <div className="min-h-screen flex flex-col bg-ivory text-charcoal">
      <header className="sticky top-0 z-50 bg-charcoal/95 backdrop-blur-md border-b border-white/10 text-white">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
          <div className="flex items-center justify-between h-20">
            <Link to="/" className="flex items-center gap-3 group">
              <div className="w-10 h-10 rounded-lg bg-gradient-to-br from-gold to-gold-dark flex items-center justify-center text-charcoal font-bold shadow-lg">
                <Building2 className="w-5 h-5" />
              </div>
              <div>
                <div className="font-serif text-xl font-bold tracking-wider text-white leading-none">SB CONSTRUCTIONS</div>
                <div className="text-[10px] tracking-[0.22em] text-gold uppercase mt-0.5">Architecture &amp; Turnkey Luxury</div>
              </div>
            </Link>

            <nav className="hidden lg:flex items-center gap-7">
              {navItems.map((item) => (
                <NavLink
                  key={item.to}
                  to={item.to}
                  end={item.to === '/'}
                  className={({ isActive }) =>
                    `text-sm font-medium tracking-wide transition-colors ${
                      isActive ? 'text-gold' : 'text-stone-300 hover:text-white'
                    }`
                  }
                >
                  {item.label}
                </NavLink>
              ))}
            </nav>

            <div className="hidden lg:flex items-center gap-3">
              {isAuthenticated ? (
                <Link to={isAdmin ? '/admin' : '/customer'} className="btn-gold !py-2 !px-4">
                  {isAdmin ? 'Admin Console' : 'Customer Portal'}
                  <ArrowUpRight className="w-4 h-4" />
                </Link>
              ) : (
                <>
                  <Link to="/login" className="text-sm text-stone-200 hover:text-gold px-3 py-2 font-medium">
                    Portal Login
                  </Link>
                  <Link to="/contact" className="btn-gold !py-2 !px-4">
                    Book Consultation
                  </Link>
                </>
              )}
            </div>

            <button
              className="lg:hidden p-2 rounded-lg text-stone-200 hover:bg-white/10"
              onClick={() => setMobileOpen(!mobileOpen)}
              aria-label="Toggle Menu"
            >
              {mobileOpen ? <X className="w-6 h-6" /> : <Menu className="w-6 h-6" />}
            </button>
          </div>
        </div>

        {mobileOpen && (
          <div className="lg:hidden bg-obsidian border-t border-white/10 px-6 py-5 space-y-3">
            {navItems.map((item) => (
              <Link
                key={item.to}
                to={item.to}
                onClick={() => setMobileOpen(false)}
                className="block py-1.5 text-stone-200 hover:text-gold text-sm font-medium"
              >
                {item.label}
              </Link>
            ))}
            <div className="pt-3 border-t border-white/10 flex flex-col gap-2">
              <Link to={isAuthenticated ? (isAdmin ? '/admin' : '/customer') : '/login'} onClick={() => setMobileOpen(false)} className="btn-gold w-full">
                {isAuthenticated ? (isAdmin ? 'Admin Console' : 'Customer Portal') : 'Client / Admin Login'}
              </Link>
            </div>
          </div>
        )}
      </header>

      <main className="flex-1">
        <Outlet />
      </main>

      <footer className="bg-charcoal text-stone-300 border-t border-white/10">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-16 grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-10">
          <div>
            <div className="font-serif text-2xl font-bold text-white tracking-wider">SB CONSTRUCTIONS</div>
            <p className="text-xs text-gold uppercase tracking-[0.2em] mt-1">Architecture • Engineering • Interiors</p>
            <p className="text-sm text-stone-400 mt-4 leading-relaxed">
              Delivering bespoke residences, commercial landmarks, and turnkey architectural home solutions with full digital project transparency.
            </p>
          </div>

          <div>
            <h4 className="text-white font-semibold text-sm uppercase tracking-wider mb-4">Company</h4>
            <ul className="space-y-2.5 text-sm">
              <li><Link to="/about" className="hover:text-gold">About SB Constructions</Link></li>
              <li><Link to="/services" className="hover:text-gold">Our 12+ Services</Link></li>
              <li><Link to="/projects" className="hover:text-gold">Project Portfolio</Link></li>
              <li><Link to="/team" className="hover:text-gold">Leadership &amp; Team</Link></li>
              <li><Link to="/testimonials" className="hover:text-gold">Client Testimonials</Link></li>
            </ul>
          </div>

          <div>
            <h4 className="text-white font-semibold text-sm uppercase tracking-wider mb-4">Client Resources</h4>
            <ul className="space-y-2.5 text-sm">
              <li><Link to="/login" className="hover:text-gold">Customer Portal Login</Link></li>
              <li><Link to="/register" className="hover:text-gold">Create Customer Account</Link></li>
              <li><Link to="/faq" className="hover:text-gold">Frequently Asked Questions</Link></li>
              <li><Link to="/privacy" className="hover:text-gold">Privacy Policy</Link></li>
              <li><Link to="/terms" className="hover:text-gold">Terms &amp; Conditions</Link></li>
            </ul>
          </div>

          <div>
            <h4 className="text-white font-semibold text-sm uppercase tracking-wider mb-4">Head Office</h4>
            <p className="text-sm text-stone-400 leading-relaxed">
              Level 4, Jubilee Enclave, HITEC City, Hyderabad, Telangana 500081
            </p>
            <p className="text-sm text-stone-300 mt-3 flex items-center gap-2">
              <Phone className="w-4 h-4 text-gold" /> +91 90005 24501
            </p>
            <p className="text-sm text-stone-400 mt-1">contact@sbconstructions.in</p>
            <a
              href={`https://wa.me/${whatsappNumber}?text=Hello%20SB%20Constructions%2C%20I%20would%20like%20to%20discuss%20a%20construction%20project.`}
              target="_blank"
              rel="noreferrer"
              className="mt-4 inline-flex items-center gap-2 text-xs font-semibold uppercase tracking-wider text-gold hover:text-gold-light"
            >
              <MessageCircle className="w-4 h-4" /> WhatsApp Consultation
            </a>
          </div>
        </div>
        <div className="border-t border-white/10 py-5 text-center text-xs text-stone-500">
          © {new Date().getFullYear()} SB CONSTRUCTIONS. All rights reserved. Built with Java 21, Spring Boot 3 &amp; React.
        </div>
      </footer>

      {/* Floating WhatsApp CTA */}
      <a
        href={`https://wa.me/${whatsappNumber}?text=Hello%20SB%20Constructions%2C%20I%20would%20like%20a%20project%20quote.`}
        target="_blank"
        rel="noreferrer"
        aria-label="Chat on WhatsApp"
        className="fixed bottom-6 right-6 z-40 flex items-center gap-2 rounded-full bg-emerald-600 text-white px-4 py-3 shadow-xl hover:bg-emerald-700 transition-all"
      >
        <MessageCircle className="w-5 h-5" />
        <span className="hidden sm:inline text-xs font-semibold tracking-wide">WhatsApp Us</span>
      </a>
    </div>
  );
};
