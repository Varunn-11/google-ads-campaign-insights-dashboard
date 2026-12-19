import React from 'react';
import { Menu } from 'lucide-react';
import { useAuth } from '../../context/AuthContext';

export default function Navbar({ title, onToggleSidebar, action }) {
  const { user } = useAuth();

  return (
    <header className="app-topbar no-print">
      <div className="d-flex align-items-center gap-3 min-w-0">
        <button
          type="button"
          className="btn btn-outline-secondary btn-sm d-lg-none"
          onClick={onToggleSidebar}
          aria-label="Open navigation menu"
        >
          <Menu size={18} />
        </button>
        <h1 className="h6 mb-0 fw-semibold text-truncate">{title}</h1>
      </div>

      <div className="d-flex align-items-center gap-3 flex-shrink-0">
        {action}
        <div className="text-end d-none sm-block d-sm-block">
          <div className="small fw-medium text-dark text-nowrap">{user?.fullName || 'Advertiser'}</div>
          <div className="text-muted text-nowrap" style={{ fontSize: '0.75rem' }}>
            {user?.email || ''}
          </div>
        </div>
      </div>
    </header>
  );
}
