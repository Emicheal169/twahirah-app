import {
  BookOpen,
  CalendarCheck,
  FilePlus2,
  LayoutDashboard,
  Library,
  LogOut,
  MessageSquare,
  ShieldCheck,
  Users,
  Wallet,
  X,
} from 'lucide-react';
import type { NavRoute, UserProfile } from '../types';

interface SidebarProps {
  user: UserProfile;
  activeRoute: NavRoute;
  onNavigate: (route: NavRoute) => void;
  onLogout: () => void;
  mobileOpen: boolean;
  onCloseMobile: () => void;
}

interface NavItem {
  id: NavRoute;
  label: string;
  icon: typeof LayoutDashboard;
}

export function Sidebar({
  user,
  activeRoute,
  onNavigate,
  onLogout,
  mobileOpen,
  onCloseMobile,
}: SidebarProps) {
  const mainItems: NavItem[] = [
    { id: 'dashboard', label: 'Dashboard', icon: LayoutDashboard },
    { id: 'courses', label: 'All Courses', icon: Library },
    { id: 'attendance', label: 'Attendance', icon: CalendarCheck },
    { id: 'payments', label: 'Mobile Money', icon: Wallet },
    { id: 'feedback', label: 'Teacher Feedback', icon: MessageSquare },
  ];

  const staffItems: NavItem[] = [];
  if (user.role === 'admin') {
    staffItems.push({ id: 'admin_payments', label: 'Verify MoMo', icon: ShieldCheck });
  }
  if (user.role === 'admin' || user.role === 'teacher') {
    staffItems.push({ id: 'admin_add_lesson', label: 'Add Lesson', icon: FilePlus2 });
  }
  if (user.role === 'admin') {
    staffItems.push({ id: 'admin_users', label: 'Accounts', icon: Users });
  }

  function handleSelect(route: NavRoute) {
    onNavigate(route);
    onCloseMobile();
  }

  const initial = user.full_name.trim().charAt(0).toUpperCase() || 'S';

  const content = (
    <div className="h-full flex flex-col bg-white border-r border-[#E1E6E0]">
      {/* Brand header */}
      <div className="h-16 px-5 flex items-center justify-between border-b border-[#E1E6E0] shrink-0">
        <button
          type="button"
          onClick={() => handleSelect('dashboard')}
          className="flex items-center gap-2.5 text-left cursor-pointer whitespace-nowrap"
        >
          <BookOpen className="w-5 h-5 text-[#0F6B4E] shrink-0" strokeWidth={1.8} />
          <span className="font-display text-lg font-semibold tracking-tight text-[#14201C]">
            Twahirah
          </span>
        </button>
        <button
          type="button"
          onClick={onCloseMobile}
          aria-label="Close navigation menu"
          className="lg:hidden p-2 text-[#50615A] hover:text-[#14201C] cursor-pointer"
        >
          <X className="w-5 h-5" />
        </button>
      </div>

      {/* User account summary */}
      <div className="px-5 py-5 border-b border-[#E1E6E0]">
        <div className="flex items-center gap-3">
          <div className="w-10 h-10 rounded-full bg-[#0F6B4E] text-white flex items-center justify-center font-display font-semibold text-base shrink-0">
            {initial}
          </div>
          <div className="min-w-0">
            <div className="text-sm font-semibold text-[#14201C] truncate">{user.full_name}</div>
            <div className="text-xs font-mono tabular-nums text-[#50615A] truncate">
              {user.student_code} · {user.role.charAt(0).toUpperCase() + user.role.slice(1)}
            </div>
          </div>
        </div>
      </div>

      {/* Navigation groups */}
      <nav className="flex-1 overflow-y-auto px-3 py-4 space-y-6" aria-label="Portal navigation">
        <ul className="space-y-1">
          {mainItems.map((item) => {
            const Icon = item.icon;
            const isActive =
              activeRoute === item.id || (activeRoute === 'classroom' && item.id === 'dashboard');
            return (
              <li key={item.id}>
                <button
                  type="button"
                  onClick={() => handleSelect(item.id)}
                  className={`w-full flex items-center gap-3 px-3 py-2.5 text-sm font-medium rounded-lg transition-colors whitespace-nowrap cursor-pointer ${
                    isActive
                      ? 'bg-[#EDF5F1] text-[#0F6B4E]'
                      : 'text-[#50615A] hover:text-[#14201C] hover:bg-[#F6F7F4]'
                  }`}
                >
                  <Icon className="w-4 h-4 shrink-0" strokeWidth={isActive ? 2 : 1.7} />
                  <span>{item.label}</span>
                </button>
              </li>
            );
          })}
        </ul>

        {staffItems.length > 0 && (
          <div className="pt-4 border-t border-[#E1E6E0]">
            <p className="px-3 mb-2 text-xs font-medium text-[#50615A]">Staff Tools</p>
            <ul className="space-y-1">
              {staffItems.map((item) => {
                const Icon = item.icon;
                const isActive = activeRoute === item.id;
                return (
                  <li key={item.id}>
                    <button
                      type="button"
                      onClick={() => handleSelect(item.id)}
                      className={`w-full flex items-center gap-3 px-3 py-2.5 text-sm font-medium rounded-lg transition-colors whitespace-nowrap cursor-pointer ${
                        isActive
                          ? 'bg-[#EDF5F1] text-[#0F6B4E]'
                          : 'text-[#50615A] hover:text-[#14201C] hover:bg-[#F6F7F4]'
                      }`}
                    >
                      <Icon className="w-4 h-4 shrink-0" strokeWidth={isActive ? 2 : 1.7} />
                      <span>{item.label}</span>
                    </button>
                  </li>
                );
              })}
            </ul>
          </div>
        )}
      </nav>

      {/* Sign out */}
      <div className="p-3 border-t border-[#E1E6E0] shrink-0">
        <button
          type="button"
          onClick={onLogout}
          className="w-full flex items-center gap-3 px-3 py-2.5 text-sm font-medium text-[#9A2B2B] hover:bg-[#FDF2F2] rounded-lg transition-colors whitespace-nowrap cursor-pointer"
        >
          <LogOut className="w-4 h-4 shrink-0" strokeWidth={1.8} />
          <span>Sign Out</span>
        </button>
      </div>
    </div>
  );

  return (
    <>
      {/* Desktop persistent sidebar */}
      <aside className="hidden lg:block w-[256px] shrink-0 h-screen sticky top-0 no-print">
        {content}
      </aside>

      {/* Mobile slide-over drawer */}
      {mobileOpen && (
        <div className="fixed inset-0 z-50 lg:hidden flex no-print">
          <div
            className="fixed inset-0 bg-[#14201C]/40 backdrop-blur-[1px]"
            onClick={onCloseMobile}
            aria-hidden="true"
          />
          <aside className="relative z-10 w-[272px] max-w-[85vw] h-full shadow-xl">{content}</aside>
        </div>
      )}
    </>
  );
}
