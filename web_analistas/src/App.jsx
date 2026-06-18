import { useState, useEffect, useCallback, useRef } from 'react';
import { BrowserRouter as Router, Routes, Route, Navigate, useNavigate, useLocation } from 'react-router-dom';
import { LogIn, LayoutDashboard, Users, FileText, Activity, AlertCircle, BarChart3, LogOut, CheckCircle, XCircle, Clock, Filter, RefreshCw, MessageSquare, X, TrendingUp, Wallet, ShieldAlert } from 'lucide-react';
import { supabase } from './supabaseClient';
import './index.css';

// ──────────────────────────────────────
// Custom Hook: Scroll Reveal Observer
// ──────────────────────────────────────
const useScrollReveal = () => {
  const observerRef = useRef(null);

  useEffect(() => {
    observerRef.current = new IntersectionObserver(
      (entries) => {
        entries.forEach((entry) => {
          if (entry.isIntersecting) {
            entry.target.classList.add('revealed');
            observerRef.current?.unobserve(entry.target);
          }
        });
      },
      { threshold: 0.1, rootMargin: '0px 0px -40px 0px' }
    );

    const elements = document.querySelectorAll('.scroll-reveal');
    elements.forEach((el) => observerRef.current?.observe(el));

    return () => observerRef.current?.disconnect();
  });
};

// ──────────────────────────────────────
// Floating Orbs Background Component
// ──────────────────────────────────────
function FloatingOrbs() {
  return (
    <>
      <div className="floating-orb floating-orb--1" />
      <div className="floating-orb floating-orb--2" />
      <div className="floating-orb floating-orb--3" />
    </>
  );
}

// ──────────────────────────────────────
// Auth Hook
// ──────────────────────────────────────
const useAuth = () => {
  const [session, setSession] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    supabase.auth.getSession().then(({ data: { session } }) => {
      setSession(session);
      setLoading(false);
    });

    const {
      data: { subscription },
    } = supabase.auth.onAuthStateChange((_event, session) => {
      setSession(session);
    });

    return () => subscription.unsubscribe();
  }, []);

  const logout = async () => {
    await supabase.auth.signOut();
  };

  return { isAuthenticated: !!session, session, logout, loading };
};

// ──────────────────────────────────────
// Login Page — Glassmorphism + Orbs
// ──────────────────────────────────────
function LoginPage() {
  const [loading, setLoading] = useState(false);
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [errorMsg, setErrorMsg] = useState('');

  const handleSubmit = async (e) => {
    e.preventDefault();
    setLoading(true);
    setErrorMsg('');
    
    const { error } = await supabase.auth.signInWithPassword({
      email: email,
      password: password,
    });

    if (error) {
      setErrorMsg(error.message);
      setLoading(false);
    }
  };

  return (
    <div className="login-container">
      {/* Background orbs */}
      <div className="login-orb login-orb--1" />
      <div className="login-orb login-orb--2" />

      <div className="glass-panel login-card">
        <div className="login-form-side">
          <div style={{ marginBottom: '36px' }}>
            <h1 className="gradient-text" style={{ fontSize: '2.4rem', marginBottom: '8px', lineHeight: 1.2 }}>
              Banco Andino
            </h1>
            <p style={{ color: 'var(--secondary-ink)', fontSize: '0.95rem' }}>
              Portal de Analistas y Fuerza de Ventas
            </p>
          </div>

          <form onSubmit={handleSubmit} style={{ display: 'flex', flexDirection: 'column', gap: '22px' }}>
            {errorMsg && (
              <div style={{ 
                color: 'var(--error)', 
                padding: '12px 16px', 
                background: 'rgba(231,68,86,0.1)', 
                borderRadius: '12px',
                border: '1px solid rgba(231,68,86,0.15)',
                fontSize: '0.9rem',
                display: 'flex',
                alignItems: 'center',
                gap: '8px'
              }}>
                <AlertCircle size={16} />
                {errorMsg}
              </div>
            )}
            
            <div>
              <label style={{ display: 'block', marginBottom: '8px', fontWeight: 500, color: 'var(--secondary-ink)', fontSize: '0.9rem' }}>
                Correo Electrónico
              </label>
              <input 
                type="email" 
                className="input-field" 
                placeholder="analista@bancoandino.com" 
                value={email}
                onChange={(e) => setEmail(e.target.value)}
                required 
              />
            </div>
            
            <div>
              <label style={{ display: 'block', marginBottom: '8px', fontWeight: 500, color: 'var(--secondary-ink)', fontSize: '0.9rem' }}>
                Contraseña
              </label>
              <input 
                type="password" 
                className="input-field" 
                placeholder="Ingresa tu contraseña" 
                value={password}
                onChange={(e) => setPassword(e.target.value)}
                required 
              />
            </div>

            <button 
              type="submit" 
              className="btn-primary" 
              style={{ marginTop: '8px', display: 'flex', justifyContent: 'center', alignItems: 'center', gap: '10px', padding: '15px 28px' }} 
              disabled={loading}
            >
              {loading ? (
                <>
                  <RefreshCw size={18} className="spin-icon" />
                  <span>Ingresando...</span>
                </>
              ) : (
                <>
                  <span>Ingresar al Portal</span>
                  <LogIn size={18} />
                </>
              )}
            </button>
          </form>
          
          <p style={{ marginTop: 'auto', paddingTop: '24px', textAlign: 'center', fontSize: '0.82rem', color: 'var(--secondary-ink)', opacity: 0.7 }}>
            Uso exclusivo interno. Acceso protegido con JWT.
          </p>
        </div>

        <div className="login-brand-side">
          <div className="shape-1" />
          <div className="shape-2" />
          <div className="shape-3" />
          <div style={{ zIndex: 2, color: 'white', textAlign: 'center', padding: '40px', position: 'relative' }}>
            <h2 style={{ fontSize: '2.2rem', marginBottom: '16px', fontWeight: 300, lineHeight: 1.3 }}>
              Conectando<br/><b style={{ fontWeight: 700 }}>Oportunidades</b>
            </h2>
            <p style={{ opacity: 0.85, lineHeight: 1.7, fontSize: '0.95rem', maxWidth: '320px', margin: '0 auto' }}>
              Nuestra esencia es estar cerca de ti y de nuestros clientes. Gestiona la cartera con eficiencia y calidez.
            </p>
          </div>
        </div>
      </div>
    </div>
  );
}

// ──────────────────────────────────────
// Dashboard Layout — Glass Sidebar
// ──────────────────────────────────────
function DashboardLayout({ children, onLogout }) {
  const navigate = useNavigate();
  const location = useLocation();

  const navItems = [
    { path: '/dashboard', label: 'Inicio', icon: LayoutDashboard },
    { path: '/cartera', label: 'Mi Cartera', icon: Users },
    { path: '/evaluacion', label: 'Pre-evaluación', icon: Activity },
    { path: '/solicitudes', label: 'Solicitudes', icon: FileText },
    { path: '/cobranza', label: 'Cobranza', icon: AlertCircle },
    { path: '/reportes', label: 'Reportes', icon: BarChart3 },
  ];

  return (
    <div className="app-container">
      <FloatingOrbs />

      <aside className="sidebar">
        <div style={{ marginBottom: '44px', marginTop: '12px' }}>
          <h2 className="gradient-text" style={{ fontSize: '1.65rem' }}>Banco Andino</h2>
          <p style={{ fontSize: '0.72rem', color: 'var(--secondary-ink)', marginTop: '4px', letterSpacing: '0.1em', textTransform: 'uppercase' }}>Core Bancario</p>
        </div>

        <nav style={{ display: 'flex', flexDirection: 'column', gap: '4px', flex: 1 }}>
          {navItems.map((item) => {
            const isActive = location.pathname.startsWith(item.path);
            return (
              <div 
                key={item.path}
                onClick={() => navigate(item.path)}
                className={`nav-item${isActive ? ' active' : ''}`}
              >
                <item.icon size={20} className="nav-icon" />
                <span>{item.label}</span>
              </div>
            );
          })}
        </nav>

        <div 
          onClick={onLogout}
          className="nav-item nav-item--logout"
        >
          <LogOut size={20} />
          <span>Cerrar Sesión</span>
        </div>
      </aside>

      <main className="main-content">
        <header className="header-bar">
          <div>
            <h1 style={{ fontSize: '2rem', color: 'var(--ink)', fontWeight: 700 }}>
              Bienvenido, <span className="gradient-text">Asesor</span>
            </h1>
            <p style={{ color: 'var(--secondary-ink)', fontSize: '0.9rem', marginTop: '4px' }}>
              Agencia Central — Zona 1
            </p>
          </div>
          <div style={{ display: 'flex', alignItems: 'center', gap: '16px' }}>
            <div className="header-avatar">
              A
            </div>
          </div>
        </header>
        
        {children}
      </main>
    </div>
  );
}

// ──────────────────────────────────────
// Dashboard — Floating Stat Cards
// ──────────────────────────────────────
function Dashboard() {
  useScrollReveal();

  return (
    <div className="dashboard-grid">
      {/* Stat Cards — Floating */}
      <div className="glass-panel stat-card-floating scroll-reveal stagger-1">
        <div style={{ display: 'flex', alignItems: 'center', gap: '12px', marginBottom: '16px' }}>
          <div style={{ 
            width: '44px', height: '44px', borderRadius: '12px', 
            background: 'rgba(17, 135, 168, 0.15)', color: 'var(--brand-teal)',
            display: 'flex', alignItems: 'center', justifyContent: 'center' 
          }}>
            <TrendingUp size={22} />
          </div>
          <p style={{ color: 'var(--secondary-ink)', fontSize: '0.88rem', fontWeight: 500 }}>Desembolsos del mes</p>
        </div>
        <h3 style={{ fontSize: '2.1rem', color: 'var(--ink)', fontWeight: 700 }}>S/ 124,500</h3>
        <p style={{ fontSize: '0.8rem', color: 'var(--success)', marginTop: '8px', fontWeight: 500 }}>
          ↑ 12.5% vs mes anterior
        </p>
      </div>

      <div className="glass-panel stat-card-floating scroll-reveal stagger-2">
        <div style={{ display: 'flex', alignItems: 'center', gap: '12px', marginBottom: '16px' }}>
          <div style={{ 
            width: '44px', height: '44px', borderRadius: '12px', 
            background: 'rgba(40, 185, 191, 0.15)', color: 'var(--brand-aqua)',
            display: 'flex', alignItems: 'center', justifyContent: 'center' 
          }}>
            <Wallet size={22} />
          </div>
          <p style={{ color: 'var(--secondary-ink)', fontSize: '0.88rem', fontWeight: 500 }}>Cartera Activa</p>
        </div>
        <h3 style={{ fontSize: '2.1rem', color: 'var(--ink)', fontWeight: 700 }}>342 Clientes</h3>
        <p style={{ fontSize: '0.8rem', color: 'var(--brand-aqua)', marginTop: '8px', fontWeight: 500 }}>
          18 nuevos este mes
        </p>
      </div>

      <div className="glass-panel stat-card-floating scroll-reveal stagger-3">
        <div style={{ display: 'flex', alignItems: 'center', gap: '12px', marginBottom: '16px' }}>
          <div style={{ 
            width: '44px', height: '44px', borderRadius: '12px', 
            background: 'rgba(231, 68, 86, 0.12)', color: 'var(--error)',
            display: 'flex', alignItems: 'center', justifyContent: 'center' 
          }}>
            <ShieldAlert size={22} />
          </div>
          <p style={{ color: 'var(--secondary-ink)', fontSize: '0.88rem', fontWeight: 500 }}>Mora &gt; 8 días</p>
        </div>
        <h3 style={{ fontSize: '2.1rem', color: 'var(--ink)', fontWeight: 700 }}>2.4%</h3>
        <p style={{ fontSize: '0.8rem', color: 'var(--warning)', marginTop: '8px', fontWeight: 500 }}>
          ↓ 0.3% mejora este trimestre
        </p>
      </div>

      {/* Quick Actions */}
      <div className="glass-panel quick-actions-panel scroll-reveal stagger-4">
        <h3 style={{ marginBottom: '20px', color: 'var(--ink)', fontSize: '1.15rem' }}>Acciones Rápidas</h3>
        <div style={{ display: 'flex', gap: '14px', flexWrap: 'wrap' }}>
          <button className="btn-primary" style={{ display: 'flex', alignItems: 'center', gap: '8px' }}>
            <FileText size={18} /> Nueva Solicitud
          </button>
          <button className="btn-primary" style={{ 
            background: 'rgba(255,255,255,0.05)', 
            color: 'var(--ink)', 
            border: '1px solid rgba(255,255,255,0.1)',
            boxShadow: 'none' 
          }}>
            Consultar Buró
          </button>
          <button className="btn-primary" style={{ 
            background: 'rgba(255,255,255,0.05)', 
            color: 'var(--ink)', 
            border: '1px solid rgba(255,255,255,0.1)',
            boxShadow: 'none' 
          }}>
            Simular Préstamo
          </button>
        </div>
      </div>
    </div>
  );
}

// ──────────────────────────────────────
// Coming Soon — Animated Placeholder
// ──────────────────────────────────────
function ComingSoon({ title }) {
  return (
    <div className="glass-panel coming-soon-panel scroll-reveal">
      <div className="coming-icon" style={{ marginBottom: '24px' }}>
        <Activity size={52} color="var(--brand-teal)" />
      </div>
      <h2 style={{ color: 'var(--ink)', marginBottom: '14px', fontSize: '1.5rem' }}>{title}</h2>
      <p style={{ color: 'var(--secondary-ink)', maxWidth: '400px', margin: '0 auto', lineHeight: 1.7 }}>
        Este módulo está en construcción. Estará disponible próximamente.
      </p>
    </div>
  );
}

// ──────────────────────────────────────
// Solicitudes Page (Production)
// ──────────────────────────────────────
function SolicitudesPage() {
  const [solicitudes, setSolicitudes] = useState([]);
  const [loading, setLoading] = useState(true);
  const [activeFilter, setActiveFilter] = useState('todos');
  const [toast, setToast] = useState(null);

  // Approval modal state
  const [approveModal, setApproveModal] = useState({ open: false, solicitud: null });
  const [approveAmount, setApproveAmount] = useState('');
  const [approveLoading, setApproveLoading] = useState(false);

  // Rejection modal state
  const [rejectModal, setRejectModal] = useState({ open: false, solicitud: null });
  const [rejectMotivo, setRejectMotivo] = useState('');
  const [rejectLoading, setRejectLoading] = useState(false);

  useScrollReveal();

  const showToast = useCallback((message, type = 'success') => {
    setToast({ message, type });
    setTimeout(() => setToast(null), 4000);
  }, []);

  const fetchSolicitudes = useCallback(async () => {
    const { data, error } = await supabase
      .from('solicitudes_credito')
      .select('*')
      .order('fecha_solicitud', { ascending: false });

    if (error) {
      showToast('Error al cargar solicitudes: ' + error.message, 'error');
    } else if (data) {
      setSolicitudes(data);
    }
    setLoading(false);
  }, [showToast]);

  useEffect(() => {
    fetchSolicitudes();

    const channel = supabase
      .channel('solicitudes-changes')
      .on('postgres_changes', { event: '*', schema: 'public', table: 'solicitudes_credito' }, () => {
        fetchSolicitudes();
      })
      .subscribe();

    return () => {
      supabase.removeChannel(channel);
    };
  }, [fetchSolicitudes]);

  // --- Counts ---
  const counts = {
    todos: solicitudes.length,
    pendiente: solicitudes.filter(s => s.estado === 'pendiente').length,
    aprobado: solicitudes.filter(s => s.estado === 'aprobado').length,
    rechazado: solicitudes.filter(s => s.estado === 'rechazado').length,
    desembolsado: solicitudes.filter(s => s.estado === 'desembolsado').length,
  };



  // --- Format date ---
  const formatDate = (dateStr) => {
    const d = new Date(dateStr);
    return d.toLocaleDateString('es-PE', { day: '2-digit', month: 'short', year: 'numeric' });
  };

  const formatCurrency = (amount) => {
    return Number(amount).toLocaleString('es-PE', { minimumFractionDigits: 2, maximumFractionDigits: 2 });
  };

  // --- Approve flow ---
  const [approveDate, setApproveDate] = useState('');

  const openApproveModal = (sol) => {
    setApproveAmount(String(sol.monto_solicitado));
    setApproveDate('');
    setApproveModal({ open: true, solicitud: sol });
  };

  const closeApproveModal = () => {
    setApproveModal({ open: false, solicitud: null });
    setApproveAmount('');
    setApproveDate('');
    setApproveLoading(false);
  };

  const confirmApproval = async () => {
    const sol = approveModal.solicitud;
    if (!sol) return;

    const monto = parseFloat(approveAmount);
    if (isNaN(monto) || monto <= 0) {
      showToast('Ingrese un monto válido mayor a 0.', 'error');
      return;
    }

    if (!approveDate) {
      showToast('Ingrese la fecha de desembolso.', 'error');
      return;
    }

    setApproveLoading(true);
    try {
      const functionName = sol.destino ? 'aprobar_solicitud_empresarial' : 'aprobar_solicitud';
      const { error } = await supabase.rpc(functionName, {
        p_solicitud_id: sol.id,
        p_monto_aprobado: monto,
      });
      if (error) throw error;
      
      const v_tea = sol.con_seguro ? 0.4092 : 0.4392;
      const v_tem = Math.pow(1 + v_tea, 1.0 / 12) - 1;
      const v_factor = (v_tem * Math.pow(1 + v_tem, sol.plazo_meses)) / (Math.pow(1 + v_tem, sol.plazo_meses) - 1);
      const cuota_final = parseFloat((monto * v_factor).toFixed(2));

      // Update with fecha_desembolso, cuota_final and estado
      await supabase
        .from('solicitudes_credito')
        .update({ 
           fecha_desembolso: approveDate,
           cuota_final: cuota_final,
           estado: 'desembolsado' 
        })
        .eq('id', sol.id);

      showToast(`Solicitud de ${sol.cliente_nombres} ${sol.cliente_apellidos} aprobada por S/ ${formatCurrency(monto)}.`);
      closeApproveModal();
      fetchSolicitudes();
    } catch (e) {
      showToast('Error al aprobar: ' + (e.message || 'Error desconocido'), 'error');
      setApproveLoading(false);
    }
  };

  // --- Reject flow ---
  const openRejectModal = (sol) => {
    setRejectMotivo('');
    setRejectModal({ open: true, solicitud: sol });
  };

  const closeRejectModal = () => {
    setRejectModal({ open: false, solicitud: null });
    setRejectMotivo('');
    setRejectLoading(false);
  };

  const confirmRejection = async () => {
    const sol = rejectModal.solicitud;
    if (!sol) return;

    if (!rejectMotivo.trim()) {
      showToast('Debe ingresar un motivo de rechazo.', 'error');
      return;
    }

    setRejectLoading(true);
    try {
      const { error } = await supabase.rpc('rechazar_solicitud', {
        p_solicitud_id: sol.id,
        p_motivo: rejectMotivo.trim(),
      });
      if (error) throw error;

      await supabase
        .from('solicitudes_credito')
        .update({ 
           motivo_rechazo: rejectMotivo.trim()
        })
        .eq('id', sol.id);

      showToast(`Solicitud de ${sol.cliente_nombres} ${sol.cliente_apellidos} rechazada.`);
      closeRejectModal();
      fetchSolicitudes();
    } catch (e) {
      showToast('Error al rechazar: ' + (e.message || 'Error desconocido'), 'error');
      setRejectLoading(false);
    }
  };

  // --- Status badge helper ---
  const statusBadge = (estado) => {
    const map = {
      enviado: { bg: 'rgba(240, 173, 54, 0.12)', color: 'var(--warning)', label: 'Enviado', Icon: Clock },
      en_evaluacion: { bg: 'rgba(240, 173, 54, 0.12)', color: 'var(--warning)', label: 'En Evaluación', Icon: Activity },
      en_comite: { bg: 'rgba(240, 173, 54, 0.12)', color: 'var(--warning)', label: 'En Comité', Icon: Users },
      pendiente: { bg: 'rgba(240, 173, 54, 0.12)', color: 'var(--warning)', label: 'Pendiente', Icon: Clock },
      aprobado: { bg: 'rgba(46, 204, 113, 0.12)', color: 'var(--success)', label: 'Aprobado', Icon: CheckCircle },
      desembolsado: { bg: 'rgba(17, 135, 168, 0.12)', color: 'var(--brand-teal)', label: 'Desembolsado', Icon: CheckCircle },
      rechazado: { bg: 'rgba(231, 68, 86, 0.12)', color: 'var(--error)', label: 'Rechazado', Icon: XCircle },
    };
    const s = map[estado] || map.pendiente;
    return (
      <span className="status-badge" style={{ backgroundColor: s.bg, color: s.color }}>
        <s.Icon size={13} />
        {s.label}
      </span>
    );
  };

  // --- Loading state ---
  if (loading) {
    return (
      <div style={{ display: 'flex', flexDirection: 'column', alignItems: 'center', justifyContent: 'center', padding: '80px 24px', gap: '16px' }}>
        <RefreshCw size={36} color="var(--brand-teal)" className="spin-icon" />
        <p style={{ color: 'var(--secondary-ink)', fontSize: '1.1rem' }}>Cargando solicitudes...</p>
      </div>
    );
  }

  // Helper to check if a request needs action
  const isPendingAction = (estado) => ['pendiente', 'enviado', 'en_evaluacion', 'en_comite'].includes(estado);

  // --- Tab config ---
  const tabs = [
    { key: 'todos', label: 'Todas', count: counts.todos },
    { key: 'pendientes_action', label: 'Pendientes', count: solicitudes.filter(s => isPendingAction(s.estado)).length },
    { key: 'aprobado', label: 'Aprobadas', count: counts.aprobado },
    { key: 'desembolsado', label: 'Desembolsadas', count: counts.desembolsado },
    { key: 'rechazado', label: 'Rechazadas', count: counts.rechazado },
  ];

  // --- Filtered list ---
  const filtered = activeFilter === 'todos'
    ? solicitudes
    : (activeFilter === 'pendientes_action' ? solicitudes.filter(s => isPendingAction(s.estado)) : solicitudes.filter(s => s.estado === activeFilter));

  // --- Stats cards config ---
  const statsCards = [
    { label: 'Pendientes', value: solicitudes.filter(s => isPendingAction(s.estado)).length, color: 'var(--warning)', Icon: Clock },
    { label: 'Aprobadas', value: counts.aprobado, color: 'var(--success)', Icon: CheckCircle },
    { label: 'Rechazadas', value: counts.rechazado, color: 'var(--error)', Icon: XCircle },
    { label: 'Total', value: counts.todos, color: 'var(--brand-teal)', Icon: FileText },
  ];

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: '24px' }}>

      {/* Toast notification */}
      {toast && (
        <div className={`sol-toast ${toast.type === 'error' ? 'sol-toast--error' : 'sol-toast--success'}`}>
          {toast.type === 'error' ? <AlertCircle size={18} /> : <CheckCircle size={18} />}
          <span>{toast.message}</span>
          <button className="sol-toast__close" onClick={() => setToast(null)}><X size={14} /></button>
        </div>
      )}

      {/* Header */}
      <div className="scroll-reveal" style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
        <div>
          <h2 style={{ color: 'var(--ink)', marginBottom: '4px', fontSize: '1.5rem' }}>Gestión de Solicitudes</h2>
          <p style={{ color: 'var(--secondary-ink)', fontSize: '0.9rem' }}>Evalúa, aprueba o rechaza las solicitudes de crédito</p>
        </div>
        <button onClick={fetchSolicitudes} className="btn-primary" style={{ 
          display: 'flex', alignItems: 'center', gap: '8px', 
          background: 'rgba(255,255,255,0.05)', 
          color: 'var(--ink)', 
          border: '1px solid rgba(255,255,255,0.1)',
          boxShadow: 'none' 
        }}>
          <RefreshCw size={16} /> Actualizar
        </button>
      </div>

      {/* Summary cards — Floating */}
      <div className="sol-stats-grid">
        {statsCards.map((card, i) => (
          <div key={card.label} className={`glass-panel sol-stat-card scroll-reveal stagger-${i + 1}`}>
            <div className="sol-stat-card__icon" style={{ backgroundColor: card.color + '18', color: card.color }}>
              <card.Icon size={22} />
            </div>
            <div>
              <p className="sol-stat-card__label">{card.label}</p>
              <h3 className="sol-stat-card__value">{card.value}</h3>
            </div>
          </div>
        ))}
      </div>

      {/* Filter tabs */}
      <div className="sol-tabs-bar scroll-reveal stagger-5">
        <div className="sol-tabs">
          {tabs.map((tab) => (
            <button
              key={tab.key}
              className={`tab-btn${activeFilter === tab.key ? ' active' : ''}`}
              onClick={() => setActiveFilter(tab.key)}
            >
              {tab.label}
              <span className="tab-btn__count">{tab.count}</span>
            </button>
          ))}
        </div>
      </div>

      {/* Table */}
      {filtered.length === 0 ? (
        <div className="glass-panel" style={{ padding: '56px 24px', textAlign: 'center' }}>
          <Filter size={40} color="var(--secondary-ink)" style={{ margin: '0 auto 16px', opacity: 0.4 }} />
          <p style={{ color: 'var(--secondary-ink)', fontSize: '1.05rem' }}>No hay solicitudes {activeFilter !== 'todos' ? `con estado "${activeFilter}"` : 'registradas'}.</p>
        </div>
      ) : (
        <div className="glass-panel scroll-reveal stagger-6" style={{ overflow: 'hidden' }}>
          <table className="sol-table">
            <thead>
              <tr>
                <th>Fecha</th>
                <th>Cliente</th>
                <th>Asesor</th>
                <th>Monto</th>
                <th>Estado</th>
                <th>Acciones</th>
              </tr>
            </thead>
            <tbody>
              {filtered.map((sol) => (
                <tr key={sol.id}>
                  <td>
                    <span style={{ fontWeight: 500 }}>{formatDate(sol.fecha_solicitud)}</span>
                  </td>
                  <td>
                    <div style={{ fontWeight: 600, color: 'var(--ink)' }}>{sol.cliente_nombres} {sol.cliente_apellidos}</div>
                    <div className="sol-table__sub">DNI: {sol.cliente_dni}</div>
                  </td>
                  <td>
                    <div style={{ color: 'var(--ink)' }}>{sol.asesor_campo_nombre}</div>
                    <div className="sol-table__sub">{sol.agencia_origen}</div>
                  </td>
                  <td>
                    <div style={{ fontWeight: 700, color: 'var(--brand-aqua)' }}>S/ {formatCurrency(sol.monto_solicitado)}</div>
                    <div className="sol-table__sub">{sol.plazo_meses} meses</div>
                  </td>
                  <td>{statusBadge(sol.estado)}</td>
                  <td>
                    {isPendingAction(sol.estado) ? (
                      <div style={{ display: 'flex', gap: '8px' }}>
                        <button className="sol-action-btn sol-action-btn--approve" onClick={() => openApproveModal(sol)} title="Aprobar solicitud">
                          <CheckCircle size={16} /> Aprobar
                        </button>
                        <button className="sol-action-btn sol-action-btn--reject" onClick={() => openRejectModal(sol)} title="Rechazar solicitud">
                          <XCircle size={16} /> Rechazar
                        </button>
                      </div>
                    ) : (
                      <span style={{ color: 'var(--secondary-ink)', fontSize: '0.85rem' }}>—</span>
                    )}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      {/* Approval Modal */}
      {approveModal.open && approveModal.solicitud && (
        <div className="modal-overlay" onClick={closeApproveModal}>
          <div className="glass-panel modal-content" onClick={(e) => e.stopPropagation()}>
            <div className="modal-header">
              <div className="modal-header__icon modal-header__icon--approve">
                <CheckCircle size={28} />
              </div>
              <h3 className="modal-title">Aprobar Solicitud</h3>
              <button className="modal-close" onClick={closeApproveModal}><X size={20} /></button>
            </div>

            <div className="modal-body">
              <div className="modal-info-row">
                <span className="modal-info-label">Cliente</span>
                <span className="modal-info-value">{approveModal.solicitud.cliente_nombres} {approveModal.solicitud.cliente_apellidos}</span>
              </div>
              <div className="modal-info-row">
                <span className="modal-info-label">Monto solicitado</span>
                <span className="modal-info-value" style={{ fontWeight: 700, color: 'var(--brand-aqua)' }}>S/ {formatCurrency(approveModal.solicitud.monto_solicitado)}</span>
              </div>
              <div className="modal-info-row">
                <span className="modal-info-label">Plazo</span>
                <span className="modal-info-value">{approveModal.solicitud.plazo_meses} meses</span>
              </div>

              <div style={{ marginTop: '20px' }}>
                <label style={{ display: 'block', marginBottom: '8px', fontWeight: 600, color: 'var(--ink)' }}>Fecha de desembolso</label>
                <input
                  type="date"
                  className="input-field"
                  value={approveDate}
                  onChange={(e) => setApproveDate(e.target.value)}
                  style={{ marginBottom: '16px' }}
                />
                <label style={{ display: 'block', marginBottom: '8px', fontWeight: 600, color: 'var(--ink)' }}>Monto aprobado (S/)</label>
                <input
                  type="number"
                  className="input-field"
                  value={approveAmount}
                  onChange={(e) => setApproveAmount(e.target.value)}
                  min="0"
                  step="0.01"
                  placeholder="Ingrese monto a aprobar"
                  autoFocus
                />
              </div>
            </div>

            <div className="modal-footer">
              <button className="btn-modal btn-modal--cancel" onClick={closeApproveModal} disabled={approveLoading}>Cancelar</button>
              <button className="btn-modal btn-modal--approve" onClick={confirmApproval} disabled={approveLoading}>
                {approveLoading ? 'Procesando...' : 'Confirmar Aprobación'}
              </button>
            </div>
          </div>
        </div>
      )}

      {/* Rejection Modal */}
      {rejectModal.open && rejectModal.solicitud && (
        <div className="modal-overlay" onClick={closeRejectModal}>
          <div className="glass-panel modal-content" onClick={(e) => e.stopPropagation()}>
            <div className="modal-header">
              <div className="modal-header__icon modal-header__icon--reject">
                <XCircle size={28} />
              </div>
              <h3 className="modal-title">Rechazar Solicitud</h3>
              <button className="modal-close" onClick={closeRejectModal}><X size={20} /></button>
            </div>

            <div className="modal-body">
              <div className="modal-info-row">
                <span className="modal-info-label">Cliente</span>
                <span className="modal-info-value">{rejectModal.solicitud.cliente_nombres} {rejectModal.solicitud.cliente_apellidos}</span>
              </div>
              <div className="modal-info-row">
                <span className="modal-info-label">Monto solicitado</span>
                <span className="modal-info-value" style={{ fontWeight: 700, color: 'var(--brand-aqua)' }}>S/ {formatCurrency(rejectModal.solicitud.monto_solicitado)}</span>
              </div>

              <div style={{ marginTop: '20px' }}>
                <label style={{ display: 'block', marginBottom: '8px', fontWeight: 600, color: 'var(--ink)' }}>
                  <MessageSquare size={14} style={{ marginRight: '6px', verticalAlign: 'middle' }} />
                  Motivo del rechazo
                </label>
                <textarea
                  className="input-field sol-textarea"
                  value={rejectMotivo}
                  onChange={(e) => setRejectMotivo(e.target.value)}
                  placeholder="Explique el motivo del rechazo de esta solicitud..."
                  rows={4}
                  autoFocus
                />
              </div>
            </div>

            <div className="modal-footer">
              <button className="btn-modal btn-modal--cancel" onClick={closeRejectModal} disabled={rejectLoading}>Cancelar</button>
              <button className="btn-modal btn-modal--reject" onClick={confirmRejection} disabled={rejectLoading || !rejectMotivo.trim()}>
                {rejectLoading ? 'Procesando...' : 'Confirmar Rechazo'}
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}

// ──────────────────────────────────────
// Main App Routes
// ──────────────────────────────────────
export default function App() {
  const { isAuthenticated, logout, loading } = useAuth();

  if (loading) {
    return (
      <div style={{ 
        minHeight: '100vh', 
        display: 'flex', 
        alignItems: 'center', 
        justifyContent: 'center',
        background: 'var(--page-bg)',
        flexDirection: 'column',
        gap: '16px'
      }}>
        <RefreshCw size={32} color="var(--brand-teal)" className="spin-icon" />
        <p className="gradient-text" style={{ fontSize: '1.25rem', fontFamily: 'Outfit' }}>Cargando portal...</p>
      </div>
    );
  }

  if (!isAuthenticated) {
    return <LoginPage />;
  }

  return (
    <Router>
      <DashboardLayout onLogout={logout}>
        <Routes>
          <Route path="/" element={<Navigate to="/dashboard" replace />} />
          <Route path="/dashboard" element={<Dashboard />} />
          <Route path="/cartera" element={<ComingSoon title="Mi Cartera de Clientes" />} />
          <Route path="/evaluacion" element={<ComingSoon title="Pre-evaluación y Buró" />} />
          <Route path="/solicitudes" element={<SolicitudesPage />} />
          <Route path="/cobranza" element={<ComingSoon title="Gestión de Cobranzas" />} />
          <Route path="/reportes" element={<ComingSoon title="Reportes de Productividad" />} />
        </Routes>
      </DashboardLayout>
    </Router>
  );
}
