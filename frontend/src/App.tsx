import React from 'react';
import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom';
import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { AuthProvider, useAuth } from './context/AuthContext';
import { PublicLayout } from './components/PublicLayout';
import { HomePage } from './pages/HomePage';
import {
  AboutPage, ServicesPage, ServiceDetailPage, ProjectsPage, ProjectDetailPage,
  GalleryPage, TeamPage, TestimonialsPage, ContactPage, FaqPage, LegalPage
} from './pages/PublicPages';
import { LoginPage, RegisterPage, AdminSetupPage, ForgotPasswordPage } from './pages/AuthPages';
import { CustomerPortal } from './pages/CustomerPortal';
import { AdminPortal } from './pages/AdminPortal';

const queryClient = new QueryClient();

const RequireRole: React.FC<{ role: 'ROLE_ADMIN' | 'ROLE_CUSTOMER'; children: React.ReactNode }> = ({ role, children }) => {
  const { isAuthenticated, user } = useAuth();
  if (!isAuthenticated) return <Navigate to="/login" replace />;
  if (!user?.roles.includes(role)) {
    return <Navigate to={user?.roles.includes('ROLE_ADMIN') ? '/admin' : '/customer'} replace />;
  }
  return <>{children}</>;
};

export function App() {
  return (
    <QueryClientProvider client={queryClient}>
      <AuthProvider>
        <BrowserRouter>
          <Routes>
            {/* Public Luxury Architectural Website */}
            <Route element={<PublicLayout />}>
              <Route path="/" element={<HomePage />} />
              <Route path="/about" element={<AboutPage />} />
              <Route path="/services" element={<ServicesPage />} />
              <Route path="/services/:slug" element={<ServiceDetailPage />} />
              <Route path="/projects" element={<ProjectsPage />} />
              <Route path="/projects/:id" element={<ProjectDetailPage />} />
              <Route path="/gallery" element={<GalleryPage />} />
              <Route path="/team" element={<TeamPage />} />
              <Route path="/testimonials" element={<TestimonialsPage />} />
              <Route path="/contact" element={<ContactPage />} />
              <Route path="/faq" element={<FaqPage />} />
              <Route path="/privacy" element={<LegalPage title="Privacy Policy" />} />
              <Route path="/terms" element={<LegalPage title="Terms & Conditions" />} />
              <Route path="/login" element={<LoginPage />} />
              <Route path="/register" element={<RegisterPage />} />
              <Route path="/forgot-password" element={<ForgotPasswordPage />} />
            </Route>

            {/* One-Time Secure Admin Bootstrap */}
            <Route path="/admin/setup" element={<AdminSetupPage />} />

            {/* Isolated Customer Portal */}
            <Route
              path="/customer/*"
              element={
                <RequireRole role="ROLE_CUSTOMER">
                  <CustomerPortal />
                </RequireRole>
              }
            />

            {/* Isolated Enterprise Admin Portal */}
            <Route
              path="/admin/*"
              element={
                <RequireRole role="ROLE_ADMIN">
                  <AdminPortal />
                </RequireRole>
              }
            />

            <Route path="*" element={<Navigate to="/" replace />} />
          </Routes>
        </BrowserRouter>
      </AuthProvider>
    </QueryClientProvider>
  );
}

export default App;
