import { describe, it, expect, vi } from 'vitest';
import { render, screen } from '@testing-library/react';
import App from '../App';

vi.mock('../api/client', () => ({
  default: {
    get: vi.fn().mockResolvedValue({ data: [] }),
    post: vi.fn().mockResolvedValue({ data: {} }),
    interceptors: { request: { use: vi.fn() }, response: { use: vi.fn() } },
  },
  formatINR: (v: number) => `₹${v}`,
}));

describe('SB Constructions Public Website', () => {
  it('renders SB CONSTRUCTIONS branding and Founder Spotlight on home page', () => {
    render(<App />);
    expect(screen.getAllByText(/SB CONSTRUCTIONS/i).length).toBeGreaterThan(0);
    expect(screen.getByText(/Leadership & Architectural Vision/i)).toBeInTheDocument();
    expect(screen.getByAltText(/Founder & Managing Director/i)).toHaveAttribute('src', '/images/founder.jpg');
  });
});
