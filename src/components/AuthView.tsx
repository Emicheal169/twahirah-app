import { useState, type FormEvent } from 'react';
import { ArrowRight, BookOpen, Eye, EyeOff, ShieldCheck } from 'lucide-react';
import { api, formatUgx, setAuthToken } from '../lib/api';
import type { Course, SetupStatus, UserProfile } from '../types';
import { MediaImage } from './MediaImage';

const HERO_COURTYARD = '/src/assets/images/hero_twahirah_courtyard_1797845151189.jpg';

interface AuthViewProps {
  setupStatus: SetupStatus | null;
  courses: Course[];
  onAuthenticated: (user: UserProfile) => void;
  onRefreshSetupStatus: () => void;
}

type AuthTab = 'login' | 'register' | 'admin_setup';

export function AuthView({
  setupStatus,
  courses,
  onAuthenticated,
  onRefreshSetupStatus,
}: AuthViewProps) {
  const [tab, setTab] = useState<AuthTab>('login');
  const [identifier, setIdentifier] = useState('');
  const [password, setPassword] = useState('');
  const [showPassword, setShowPassword] = useState(false);

  const [fullName, setFullName] = useState('');
  const [phone, setPhone] = useState('');
  const [email, setEmail] = useState('');
  const [regPassword, setRegPassword] = useState('');

  const [error, setError] = useState<string | null>(null);
  const [loading, setLoading] = useState(false);
  const [showCatalog, setShowCatalog] = useState(false);

  async function handleLogin(e: FormEvent) {
    e.preventDefault();
    setError(null);
    setLoading(true);
    try {
      const res = await api.post<{ token: string; user: UserProfile }>('/auth/login', {
        identifier: identifier.trim(),
        password,
      });
      setAuthToken(res.token);
      onAuthenticated(res.user);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Unable to sign in.');
    } finally {
      setLoading(false);
    }
  }

  async function handleRegister(e: FormEvent) {
    e.preventDefault();
    setError(null);
    setLoading(true);
    try {
      const res = await api.post<{ token: string; user: UserProfile }>('/auth/register', {
        full_name: fullName.trim(),
        phone_number: phone.trim(),
        email: email.trim() || null,
        password: regPassword,
      });
      setAuthToken(res.token);
      onAuthenticated(res.user);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Unable to create account.');
    } finally {
      setLoading(false);
    }
  }

  async function handleClaimAdmin(e: FormEvent) {
    e.preventDefault();
    setError(null);
    setLoading(true);
    try {
      const res = await api.post<{ token: string; user: UserProfile }>('/auth/claim-admin', {
        full_name: fullName.trim(),
        phone_number: phone.trim(),
        email: email.trim() || null,
        password: regPassword,
      });
      setAuthToken(res.token);
      onRefreshSetupStatus();
      onAuthenticated(res.user);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Unable to set up administrator account.');
    } finally {
      setLoading(false);
    }
  }

  if (showCatalog) {
    return (
      <div className="min-h-screen bg-[#F6F7F4]">
        <header className="sticky top-0 z-20 bg-white/95 backdrop-blur-sm border-b border-[#E1E6E0]">
          <div className="max-w-6xl mx-auto px-6 h-16 flex items-center justify-between gap-8">
            <button
              type="button"
              onClick={() => setShowCatalog(false)}
              className="font-display text-lg font-semibold tracking-tight text-[#14201C] whitespace-nowrap shrink-0 cursor-pointer"
            >
              Twahirah Islamic Center
            </button>
            <nav className="hidden md:flex items-center gap-6 text-sm font-medium text-[#50615A]">
              <button
                type="button"
                onClick={() => setShowCatalog(false)}
                className="hover:text-[#14201C] transition-colors whitespace-nowrap shrink-0 cursor-pointer"
              >
                Sign In
              </button>
              <span className="text-[#14201C] border-b border-[#0F6B4E] py-1 whitespace-nowrap shrink-0">
                Course Catalog
              </span>
            </nav>
            <button
              type="button"
              onClick={() => {
                setShowCatalog(false);
                setTab('register');
              }}
              className="px-4 py-2 text-sm font-medium text-white bg-[#0F6B4E] hover:bg-[#0B543D] rounded-lg transition-colors whitespace-nowrap shrink-0 cursor-pointer"
            >
              Create Account
            </button>
          </div>
        </header>

        <main className="max-w-6xl mx-auto px-6 py-12">
          <div className="max-w-2xl mb-10">
            <h1 className="text-3xl md:text-4xl font-semibold text-[#14201C] tracking-tight mb-3">
              Structured Islamic learning for every stage
            </h1>
            <p className="text-[#50615A] text-base leading-relaxed">
              Explore our current term courses. Register as a student to access lessons, attend live
              halaqahs, and submit Mobile Money tuition directly inside the portal.
            </p>
          </div>

          <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
            {courses.map((course) => (
              <article
                key={course.id}
                className="bg-white border border-[#E1E6E0] rounded-xl overflow-hidden flex flex-col"
              >
                <div className="aspect-[16/9] w-full overflow-hidden bg-[#EDF5F1]">
                  <MediaImage
                    src={course.image_url}
                    alt={course.title}
                    fallbackTitle={course.title}
                    className="w-full h-full object-cover"
                  />
                </div>
                <div className="p-6 flex flex-col flex-1">
                  <div className="flex flex-wrap items-center gap-x-2 gap-y-1 text-xs text-[#50615A] mb-2">
                    <span>{course.category}</span>
                    <span aria-hidden="true">·</span>
                    <span>{course.level}</span>
                    <span aria-hidden="true">·</span>
                    <span className="tabular-nums">{course.duration_weeks} weeks</span>
                  </div>
                  <h2 className="text-xl font-semibold text-[#14201C] mb-2">{course.title}</h2>
                  <p className="text-sm text-[#50615A] leading-relaxed mb-5 flex-1">
                    {course.description}
                  </p>
                  <div className="pt-4 border-t border-[#E1E6E0] flex items-center justify-between gap-4">
                    <div>
                      <div className="text-sm font-medium text-[#14201C]">{course.instructor_name}</div>
                      <div className="text-xs font-mono tabular-nums text-[#0F6B4E] mt-0.5">
                        {formatUgx(course.fee_ugx)}
                      </div>
                    </div>
                    <button
                      type="button"
                      onClick={() => {
                        setShowCatalog(false);
                        setTab('register');
                      }}
                      className="inline-flex items-center gap-1.5 px-4 py-2 text-sm font-medium text-[#0F6B4E] bg-[#EDF5F1] hover:bg-[#DFECE6] rounded-lg transition-colors whitespace-nowrap shrink-0 cursor-pointer"
                    >
                      Enroll
                      <ArrowRight className="w-4 h-4" />
                    </button>
                  </div>
                </div>
              </article>
            ))}
          </div>
        </main>
      </div>
    );
  }

  return (
    <div className="min-h-screen grid grid-cols-1 lg:grid-cols-12 bg-[#F6F7F4]">
      {/* Left editorial architectural showcase */}
      <div className="relative hidden lg:flex lg:col-span-6 xl:col-span-7 overflow-hidden bg-[#14201C] flex-col justify-between p-10 xl:p-14">
        <MediaImage
          src={HERO_COURTYARD}
          alt="Sunlit limestone courtyard at Twahirah Islamic Center"
          className="absolute inset-0 w-full h-full object-cover opacity-90"
        />
        <div
          className="absolute inset-0 bg-gradient-to-t from-[#0D1A15]/90 via-[#0D1A15]/35 to-[#0D1A15]/30"
          aria-hidden="true"
        />

        <div className="relative z-10 flex items-center justify-between">
          <div className="flex items-center gap-2.5 text-white">
            <BookOpen className="w-6 h-6" strokeWidth={1.6} />
            <span className="font-display text-xl font-semibold tracking-tight">
              Twahirah Islamic Center
            </span>
          </div>
        </div>

        <div className="relative z-10 max-w-xl text-white">
          <p className="text-sm font-arabic text-white/90 text-xl mb-3" dir="rtl">
            طَلَبُ الْعِلْمِ فَرِيضَةٌ عَلَىٰ كُلِّ مُسْلِمٍ
          </p>
          <h1 className="text-3xl xl:text-5xl font-semibold leading-tight tracking-tight mb-4">
            A calm home for sacred knowledge and steady study
          </h1>
          <p className="text-base text-white/85 leading-relaxed mb-8">
            Access your Quran &amp; Tajweed, Arabic, Fiqh, and Seerah classrooms, track session
            attendance, exchange feedback with teachers, and keep official Mobile Money receipts in
            one place.
          </p>
          <div className="flex flex-wrap items-center gap-x-4 gap-y-2 text-xs text-white/80 font-mono tabular-nums">
            <span>{courses.length} Active Courses</span>
            <span aria-hidden="true">·</span>
            <span>MTN MoMo &amp; Airtel Money</span>
            <span aria-hidden="true">·</span>
            <span>Kampala, Uganda</span>
          </div>
        </div>
      </div>

      {/* Right authentication panel */}
      <div className="lg:col-span-6 xl:col-span-5 flex flex-col justify-between p-6 sm:p-10 lg:p-12 bg-white lg:border-l border-[#E1E6E0]">
        <div className="flex items-center justify-between">
          <div className="flex lg:hidden items-center gap-2 text-[#14201C]">
            <BookOpen className="w-5 h-5 text-[#0F6B4E]" strokeWidth={1.8} />
            <span className="font-display text-lg font-semibold">Twahirah</span>
          </div>
          <button
            type="button"
            onClick={() => setShowCatalog(true)}
            className="text-sm font-medium text-[#50615A] hover:text-[#0F6B4E] transition-colors ml-auto cursor-pointer whitespace-nowrap shrink-0"
          >
            Browse Courses
          </button>
        </div>

        <div className="w-full max-w-md mx-auto my-8">
          <div className="mb-7">
            <h2 className="text-2xl sm:text-3xl font-semibold text-[#14201C] tracking-tight mb-2">
              {tab === 'login'
                ? 'Student Learning Portal'
                : tab === 'register'
                ? 'Student Registration'
                : 'Initial Admin Setup'}
            </h2>
            <p className="text-sm text-[#50615A]">
              {tab === 'login'
                ? 'Sign in with your phone number or email address to continue your studies.'
                : tab === 'register'
                ? 'Create your student account to receive your Student ID and start learning.'
                : 'Set up the first administrator account for Twahirah Islamic Center.'}
            </p>
          </div>

          {/* Mode segmented selector */}
          <div className="flex items-center gap-1 p-1 bg-[#F2F4F1] rounded-lg mb-6">
            <button
              type="button"
              onClick={() => {
                setTab('login');
                setError(null);
              }}
              className={`flex-1 py-2 text-sm font-medium rounded-md transition-colors whitespace-nowrap cursor-pointer ${
                tab === 'login'
                  ? 'bg-white text-[#14201C] shadow-xs'
                  : 'text-[#50615A] hover:text-[#14201C]'
              }`}
            >
              Sign In
            </button>
            <button
              type="button"
              onClick={() => {
                setTab('register');
                setError(null);
              }}
              className={`flex-1 py-2 text-sm font-medium rounded-md transition-colors whitespace-nowrap cursor-pointer ${
                tab === 'register'
                  ? 'bg-white text-[#14201C] shadow-xs'
                  : 'text-[#50615A] hover:text-[#14201C]'
              }`}
            >
              Create Account
            </button>
            {setupStatus?.adminSetupRequired && (
              <button
                type="button"
                onClick={() => {
                  setTab('admin_setup');
                  setError(null);
                }}
                className={`flex-1 py-2 text-sm font-medium rounded-md transition-colors whitespace-nowrap cursor-pointer ${
                  tab === 'admin_setup'
                    ? 'bg-white text-[#0F6B4E] shadow-xs'
                    : 'text-[#50615A] hover:text-[#14201C]'
                }`}
              >
                Admin Setup
              </button>
            )}
          </div>

          {error && (
            <div
              role="alert"
              className="mb-5 px-4 py-3 text-sm text-[#8F2424] bg-[#FDF2F2] border border-[#F2CCCC] rounded-lg"
            >
              {error}
            </div>
          )}

          {tab === 'login' && (
            <form onSubmit={handleLogin} className="space-y-4">
              <div>
                <label
                  htmlFor="login-identifier"
                  className="block text-sm font-medium text-[#14201C] mb-1.5"
                >
                  Phone Number or Email
                </label>
                <input
                  id="login-identifier"
                  type="text"
                  required
                  value={identifier}
                  onChange={(e) => setIdentifier(e.target.value)}
                  placeholder="+256700123456"
                  className="w-full h-11 px-3.5 text-sm bg-white border border-[#CFD7D1] rounded-lg focus:outline-none focus:ring-2 focus:ring-[#0F6B4E]/30 focus:border-[#0F6B4E] transition-colors"
                />
              </div>

              <div>
                <label
                  htmlFor="login-password"
                  className="block text-sm font-medium text-[#14201C] mb-1.5"
                >
                  Password
                </label>
                <div className="relative">
                  <input
                    id="login-password"
                    type={showPassword ? 'text' : 'password'}
                    required
                    value={password}
                    onChange={(e) => setPassword(e.target.value)}
                    placeholder="Enter your password"
                    className="w-full h-11 pl-3.5 pr-11 text-sm bg-white border border-[#CFD7D1] rounded-lg focus:outline-none focus:ring-2 focus:ring-[#0F6B4E]/30 focus:border-[#0F6B4E] transition-colors"
                  />
                  <button
                    type="button"
                    onClick={() => setShowPassword((prev) => !prev)}
                    aria-label={showPassword ? 'Hide password' : 'Show password'}
                    className="absolute right-2 top-1/2 -translate-y-1/2 p-2 text-[#50615A] hover:text-[#14201C] cursor-pointer"
                  >
                    {showPassword ? <EyeOff className="w-4 h-4" /> : <Eye className="w-4 h-4" />}
                  </button>
                </div>
              </div>

              <button
                type="submit"
                disabled={loading}
                className="w-full h-11 mt-2 bg-[#0F6B4E] hover:bg-[#0B543D] disabled:opacity-60 text-white text-sm font-medium rounded-lg transition-colors cursor-pointer"
              >
                {loading ? 'Signing in...' : 'Sign In'}
              </button>

              {setupStatus?.adminSetupRequired && (
                <div className="pt-4 border-t border-[#E1E6E0]">
                  <button
                    type="button"
                    onClick={() => {
                      setTab('admin_setup');
                      setError(null);
                    }}
                    className="w-full inline-flex items-center justify-center gap-2 py-2.5 text-sm font-medium text-[#0F6B4E] bg-[#EDF5F1] hover:bg-[#DFECE6] rounded-lg transition-colors cursor-pointer"
                  >
                    <ShieldCheck className="w-4 h-4" />
                    First-time center setup: claim admin account
                  </button>
                </div>
              )}
            </form>
          )}

          {(tab === 'register' || tab === 'admin_setup') && (
            <form
              onSubmit={tab === 'register' ? handleRegister : handleClaimAdmin}
              className="space-y-4"
            >
              {tab === 'admin_setup' && (
                <p className="text-xs text-[#50615A] bg-[#EDF5F1] border border-[#CFE2D8] rounded-lg px-3.5 py-2.5 leading-relaxed">
                  No administrator has been configured yet. Create the center admin account below;
                  this one-time form locks automatically afterward.
                </p>
              )}

              <div>
                <label
                  htmlFor="reg-name"
                  className="block text-sm font-medium text-[#14201C] mb-1.5"
                >
                  Full Name
                </label>
                <input
                  id="reg-name"
                  type="text"
                  required
                  value={fullName}
                  onChange={(e) => setFullName(e.target.value)}
                  placeholder="e.g. Mariam Namulondo"
                  className="w-full h-11 px-3.5 text-sm bg-white border border-[#CFD7D1] rounded-lg focus:outline-none focus:ring-2 focus:ring-[#0F6B4E]/30 focus:border-[#0F6B4E]"
                />
              </div>

              <div>
                <label
                  htmlFor="reg-phone"
                  className="block text-sm font-medium text-[#14201C] mb-1.5"
                >
                  Mobile Money / Phone Number
                </label>
                <input
                  id="reg-phone"
                  type="tel"
                  required
                  value={phone}
                  onChange={(e) => setPhone(e.target.value)}
                  placeholder="+256700123456"
                  className="w-full h-11 px-3.5 text-sm bg-white border border-[#CFD7D1] rounded-lg focus:outline-none focus:ring-2 focus:ring-[#0F6B4E]/30 focus:border-[#0F6B4E]"
                />
              </div>

              <div>
                <label
                  htmlFor="reg-email"
                  className="block text-sm font-medium text-[#14201C] mb-1.5"
                >
                  Email <span className="font-normal text-[#50615A]">(Optional)</span>
                </label>
                <input
                  id="reg-email"
                  type="email"
                  value={email}
                  onChange={(e) => setEmail(e.target.value)}
                  placeholder="student@example.com"
                  className="w-full h-11 px-3.5 text-sm bg-white border border-[#CFD7D1] rounded-lg focus:outline-none focus:ring-2 focus:ring-[#0F6B4E]/30 focus:border-[#0F6B4E]"
                />
              </div>

              <div>
                <label
                  htmlFor="reg-password"
                  className="block text-sm font-medium text-[#14201C] mb-1.5"
                >
                  Password
                </label>
                <input
                  id="reg-password"
                  type="password"
                  required
                  minLength={tab === 'admin_setup' ? 8 : 6}
                  value={regPassword}
                  onChange={(e) => setRegPassword(e.target.value)}
                  placeholder={tab === 'admin_setup' ? 'Minimum 8 characters' : 'Minimum 6 characters'}
                  className="w-full h-11 px-3.5 text-sm bg-white border border-[#CFD7D1] rounded-lg focus:outline-none focus:ring-2 focus:ring-[#0F6B4E]/30 focus:border-[#0F6B4E]"
                />
              </div>

              <button
                type="submit"
                disabled={loading}
                className="w-full h-11 mt-2 bg-[#0F6B4E] hover:bg-[#0B543D] disabled:opacity-60 text-white text-sm font-medium rounded-lg transition-colors cursor-pointer"
              >
                {loading
                  ? 'Saving...'
                  : tab === 'admin_setup'
                  ? 'Create Administrator Account'
                  : 'Register & Start Learning'}
              </button>
            </form>
          )}
        </div>

        <p className="text-xs text-[#50615A] text-center">
          Twahirah Islamic Center · Academic Portal
        </p>
      </div>
    </div>
  );
}
