import { useEffect, useState } from 'react';
import { Outlet, useLocation } from 'react-router-dom';
import { ROLES, useRole } from '../context/roleUtils';
import Navbar from './Navbar';
import Sidebar from './Sidebar';

export default function AppLayout() {
  const [mobileMenuOpen, setMobileMenuOpen] = useState(false);
  const { role, setRole } = useRole();
  const { pathname } = useLocation();

  useEffect(() => {
    const isInstructorPath = pathname.startsWith('/instructor');
    if (isInstructorPath && role !== ROLES.INSTRUCTOR) {
      setRole(ROLES.INSTRUCTOR);
    } else if (!isInstructorPath && role !== ROLES.STUDENT && pathname !== '/') {
      setRole(ROLES.STUDENT);
    }
  }, [pathname, role, setRole]);

  return (
    <div className="flex min-h-screen bg-canvas text-text-primary">
      <Sidebar
        mobileOpen={mobileMenuOpen}
        onClose={() => setMobileMenuOpen(false)}
      />

      <div className="flex min-w-0 flex-1 flex-col">
        <Navbar onOpenMenu={() => setMobileMenuOpen(true)} />
        <main className="flex-1 p-4 sm:p-6">
          <Outlet />
        </main>
      </div>
    </div>
  );
}
