import React, { useState, useEffect } from 'react';
import { 
  Link2, 
  Plus, 
  Trash2, 
  Search, 
  Calendar, 
  Copy, 
  Moon, 
  Sun,
  Activity,
  CheckCircle,
  Inbox,
  ArrowRight,
  Shield,
  Layers,
  Zap,
  Star,
  ExternalLink,
  ChevronLeft,
  ChevronRight,
  LogOut,
  User,
  Key,
  Clock,
  Edit2,
  X,
  Check,
  Compass
} from 'lucide-react';

const API_BASE_URL = 'http://localhost:8080';

export default function App() {
  // Navigation / View state ('landing' | 'dashboard')
  const [view, setView] = useState('landing');
  
  // Theme state
  const [theme, setTheme] = useState(() => {
    return localStorage.getItem('url_shortener_theme') || 'dark';
  });

  // Authentication state
  const [email, setEmail] = useState(() => localStorage.getItem('user_email') || '');
  const [accessToken, setAccessToken] = useState(() => localStorage.getItem('access_token') || '');
  const [refreshToken, setRefreshToken] = useState(() => localStorage.getItem('refresh_token') || '');
  const [showAuthModal, setShowAuthModal] = useState(false);
  const [authMode, setAuthMode] = useState('login'); // 'login' | 'signup'
  
  // Form states for login/signup
  const [authEmail, setAuthEmail] = useState('');
  const [authPassword, setAuthPassword] = useState('');
  const [authLoading, setAuthLoading] = useState(false);

  // Shortener states
  const [longUrl, setLongUrl] = useState('');
  const [customAlias, setCustomAlias] = useState('');
  const [expirationDate, setExpirationDate] = useState('');
  const [shortenLoading, setShortenLoading] = useState(false);
  const [showOptions, setShowOptions] = useState(false);
  const [recentShortened, setRecentShortened] = useState(null); // for public/anon

  // Dashboard states
  const [urls, setUrls] = useState([]);
  const [totalElements, setTotalElements] = useState(0);
  const [totalPages, setTotalPages] = useState(1);
  const [currentPage, setCurrentPage] = useState(0);
  const [searchQuery, setSearchQuery] = useState('');
  const [debouncedSearch, setDebouncedSearch] = useState('');
  const [dashboardLoading, setDashboardLoading] = useState(false);
  
  // Inline edit state
  const [editingId, setEditingId] = useState(null);
  const [editLongUrl, setEditLongUrl] = useState('');
  const [editLoading, setEditLoading] = useState(false);

  // Toast state
  const [toasts, setToasts] = useState([]);

  // Sync theme
  useEffect(() => {
    localStorage.setItem('url_shortener_theme', theme);
    if (theme === 'light') {
      document.body.className = 'theme-light';
    } else {
      document.body.className = '';
    }
  }, [theme]);

  // Debounce search input
  useEffect(() => {
    const handler = setTimeout(() => {
      setDebouncedSearch(searchQuery);
      setCurrentPage(0);
    }, 400);
    return () => clearTimeout(handler);
  }, [searchQuery]);

  // If already logged in, navigate to dashboard automatically
  useEffect(() => {
    if (accessToken) {
      setView('dashboard');
    } else {
      setView('landing');
    }
  }, [accessToken]);

  // Fetch URLs for dashboard
  useEffect(() => {
    if (view === 'dashboard' && accessToken) {
      fetchUserUrls();
    }
  }, [view, currentPage, debouncedSearch, accessToken]);

  // Toast helper
  const addToast = (message, type = 'success') => {
    const id = Date.now();
    setToasts(prev => [...prev, { id, message, type }]);
    setTimeout(() => {
      setToasts(prev => prev.filter(t => t.id !== id));
    }, 4000);
  };

  // Helper: Request Wrapper with Auto Refresh Token Logic
  const apiCall = async (endpoint, options = {}) => {
    const headers = {
      'Content-Type': 'application/json',
      ...options.headers
    };

    if (accessToken) {
      headers['Authorization'] = `Bearer ${accessToken}`;
    }

    let response = await fetch(`${API_BASE_URL}${endpoint}`, {
      ...options,
      headers
    });

    // Handle token expiration
    if (response.status === 401 && refreshToken) {
      try {
        const refreshResponse = await fetch(`${API_BASE_URL}/api/v1/auth/refresh`, {
          method: 'POST',
          headers: { 'Content-Type': 'application/json' },
          body: JSON.stringify({ refreshToken })
        });

        if (refreshResponse.ok) {
          const refreshResult = await refreshResponse.json();
          const newAccessToken = refreshResult.data.accessToken;
          const newRefreshToken = refreshResult.data.refreshToken;

          // Save new tokens
          setAccessToken(newAccessToken);
          setRefreshToken(newRefreshToken);
          localStorage.setItem('access_token', newAccessToken);
          localStorage.setItem('refresh_token', newRefreshToken);

          // Retry the original request
          headers['Authorization'] = `Bearer ${newAccessToken}`;
          response = await fetch(`${API_BASE_URL}${endpoint}`, {
            ...options,
            headers
          });
        } else {
          // Refresh token is expired or invalid
          handleLogout();
          addToast('Session expired. Please log in again.', 'error');
        }
      } catch (err) {
        console.error('Refresh token error:', err);
        handleLogout();
      }
    }

    return response;
  };

  // Fetch user's shortened URLs
  const fetchUserUrls = async () => {
    setDashboardLoading(true);
    try {
      let endpoint = `/api/v1/urls?page=${currentPage}&size=6`;
      if (debouncedSearch.trim()) {
        endpoint = `/api/v1/urls/search?keyword=${encodeURIComponent(debouncedSearch)}&page=${currentPage}&size=6`;
      }
      
      const res = await apiCall(endpoint);
      if (!res.ok) throw new Error('Failed to retrieve URLs.');
      
      const result = await res.json();
      if (result.success && result.data) {
        setUrls(result.data.content);
        setTotalElements(result.data.totalElements);
        setTotalPages(result.data.totalPages);
      }
    } catch (err) {
      console.error(err);
      addToast(err.message || 'Error fetching URLs', 'error');
    } finally {
      setDashboardLoading(false);
    }
  };

  // Create public or authenticated short URL
  const handleShorten = async (e) => {
    e.preventDefault();
    if (!longUrl) return;

    // Validate longUrl format
    const urlPattern = /^(https?|ftp|file):\/\/[-a-zA-Z0-9+&@#/%?=~_|!:,.;]*[-a-zA-Z0-9+&@#/%=~_|]$/;
    if (!urlPattern.test(longUrl)) {
      addToast('Invalid URL format. Include http:// or https://', 'error');
      return;
    }

    setShortenLoading(true);
    try {
      const payload = {
        longUrl,
        customAlias: customAlias.trim() || null,
        expirationDate: expirationDate ? new Date(expirationDate).toISOString() : null
      };

      const endpoint = accessToken ? '/api/v1/urls' : '/api/v1/urls/public';
      
      const res = await apiCall(endpoint, {
        method: 'POST',
        body: JSON.stringify(payload)
      });

      const result = await res.json();
      if (!res.ok) {
        throw new Error(result.message || 'Error creating short URL');
      }

      if (result.success && result.data) {
        if (accessToken) {
          addToast('URL shortened successfully!');
          setLongUrl('');
          setCustomAlias('');
          setExpirationDate('');
          setCurrentPage(0);
          fetchUserUrls();
        } else {
          setRecentShortened(result.data);
          addToast('Public short URL created!');
        }
      }
    } catch (err) {
      addToast(err.message, 'error');
    } finally {
      setShortenLoading(false);
    }
  };

  // Delete Short URL
  const handleDeleteUrl = async (id) => {
    if (!window.confirm('Are you sure you want to delete this short URL?')) return;
    try {
      const res = await apiCall(`/api/v1/urls/${id}`, {
        method: 'DELETE'
      });
      if (res.ok) {
        addToast('Short URL deleted.');
        fetchUserUrls();
      } else {
        const result = await res.json();
        throw new Error(result.message || 'Failed to delete URL');
      }
    } catch (err) {
      addToast(err.message, 'error');
    }
  };

  // Modify short URL target
  const handleUpdateUrl = async (id) => {
    if (!editLongUrl) return;
    
    const urlPattern = /^(https?|ftp|file):\/\/[-a-zA-Z0-9+&@#/%?=~_|!:,.;]*[-a-zA-Z0-9+&@#/%=~_|]$/;
    if (!urlPattern.test(editLongUrl)) {
      addToast('Invalid URL format. Include http:// or https://', 'error');
      return;
    }

    setEditLoading(true);
    try {
      const res = await apiCall(`/api/v1/urls/${id}`, {
        method: 'PUT',
        body: JSON.stringify({ longUrl: editLongUrl })
      });

      const result = await res.json();
      if (!res.ok) {
        throw new Error(result.message || 'Failed to update URL');
      }

      addToast('Destination URL updated.');
      setEditingId(null);
      setEditLongUrl('');
      fetchUserUrls();
    } catch (err) {
      addToast(err.message, 'error');
    } finally {
      setEditLoading(false);
    }
  };

  // Authentication: Sign Up or Log In
  const handleAuthSubmit = async (e) => {
    e.preventDefault();
    if (!authEmail || !authPassword) return;

    setAuthLoading(true);
    try {
      const endpoint = authMode === 'login' ? '/api/v1/auth/login' : '/api/v1/auth/signup';
      const res = await fetch(`${API_BASE_URL}${endpoint}`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ email: authEmail, password: authPassword })
      });

      const result = await res.json();
      if (!res.ok) {
        throw new Error(result.message || 'Authentication failed');
      }

      if (result.success && result.data) {
        const { accessToken, refreshToken, email } = result.data;
        
        setAccessToken(accessToken);
        setRefreshToken(refreshToken);
        setEmail(email);
        
        localStorage.setItem('access_token', accessToken);
        localStorage.setItem('refresh_token', refreshToken);
        localStorage.setItem('user_email', email);
        
        addToast(authMode === 'login' ? 'Welcome back!' : 'Account registered successfully!');
        setShowAuthModal(false);
        setAuthEmail('');
        setAuthPassword('');
        setView('dashboard');
      }
    } catch (err) {
      addToast(err.message, 'error');
    } finally {
      setAuthLoading(false);
    }
  };

  // Logout handler
  const handleLogout = () => {
    setAccessToken('');
    setRefreshToken('');
    setEmail('');
    localStorage.removeItem('access_token');
    localStorage.removeItem('refresh_token');
    localStorage.removeItem('user_email');
    setUrls([]);
    setView('landing');
    addToast('Logged out successfully.');
  };

  // Copy shortened link to clipboard
  const handleCopyLink = (link) => {
    navigator.clipboard.writeText(link);
    addToast('Short Link copied to clipboard!');
  };

  // Toggle Theme helper
  const toggleTheme = () => {
    setTheme(prev => prev === 'light' ? 'dark' : 'light');
  };

  // Calculate clicks metrics
  const totalClicks = urls.reduce((sum, item) => sum + item.clicks, 0);

  return (
    <div className="app-container">
      {/* Background glow spots */}
      <div className="glow-spot-1"></div>
      <div className="glow-spot-2"></div>

      {/* Navbar */}
      <header className="navbar-wrapper">
        <div className="navbar">
          <a href="#" className="logo-group" onClick={(e) => { e.preventDefault(); if (!accessToken) setView('landing'); }}>
            <div className="logo-icon">
              <Link2 size={20} />
            </div>
            <span>NanoUrl</span>
          </a>

          <nav className="nav-links">
            {view === 'landing' ? (
              <>
                <a href="#features" className="nav-link">Features</a>
                <a href="#analytics" className="nav-link">Analytics</a>
              </>
            ) : (
              <span className="nav-link" style={{ cursor: 'default' }}>Dashboard Console</span>
            )}
          </nav>

          <div className="nav-actions">
            {/* Theme toggle */}
            <button onClick={toggleTheme} className="btn-icon" title="Toggle Theme">
              {theme === 'light' ? <Moon size={18} /> : <Sun size={18} />}
            </button>

            {accessToken ? (
              <button onClick={handleLogout} className="btn btn-secondary">
                <LogOut size={16} />
                <span>Sign Out</span>
              </button>
            ) : (
              <button onClick={() => { setAuthMode('login'); setShowAuthModal(true); }} className="btn btn-primary">
                <User size={16} />
                <span>Sign In</span>
              </button>
            )}
          </div>
        </div>
      </header>

      {/* Main Content Area */}
      {view === 'landing' ? (
        // --- LANDING VIEW ---
        <main style={{ flex: 1 }}>
          <section className="hero-wrapper">
            <div className="hero-badge">
              <Star size={12} fill="currentColor" />
              <span>Free Unlimited Public Shortening</span>
            </div>
            <h1 className="hero-title">
              Shorten links. <span className="title-gradient">Expand influence.</span>
            </h1>
            <p className="hero-subtitle">
              Paste long destination links, customize short aliases, and secure expirations with our state-of-the-art URL redirect console.
            </p>

            {/* Quick Shortener Panel */}
            <div className="main-input-card pulse-glow">
              <form onSubmit={handleShorten}>
                <div className="shorten-form-group">
                  <div className="input-field-wrapper">
                    <Compass size={18} className="input-icon" />
                    <input 
                      type="text" 
                      placeholder="Paste your long link here (e.g. https://google.com)..." 
                      value={longUrl}
                      onChange={(e) => setLongUrl(e.target.value)}
                      className="text-input"
                      required
                    />
                  </div>
                  <button type="submit" disabled={shortenLoading} className="btn btn-primary" style={{ padding: '14px 28px' }}>
                    {shortenLoading ? (
                      <Activity size={18} style={{ animation: 'spin 1s linear infinite' }} />
                    ) : (
                      <>
                        <span>Shorten Link</span>
                        <ArrowRight size={18} />
                      </>
                    )}
                  </button>
                </div>

                <button 
                  type="button" 
                  onClick={() => setShowOptions(!showOptions)} 
                  className="optional-configs-toggle"
                >
                  <Layers size={14} />
                  <span>{showOptions ? 'Hide advanced settings' : 'Show advanced settings (Alias & Expiry)'}</span>
                </button>

                {showOptions && (
                  <div className="optional-configs">
                    <div className="config-group">
                      <span className="config-label">Custom Alias</span>
                      <input 
                        type="text" 
                        placeholder="e.g. custom-link"
                        value={customAlias}
                        onChange={(e) => setCustomAlias(e.target.value)}
                        className="config-input"
                      />
                    </div>
                    <div className="config-group">
                      <span className="config-label">Expiry Date</span>
                      <input 
                        type="datetime-local" 
                        value={expirationDate}
                        onChange={(e) => setExpirationDate(e.target.value)}
                        className="config-input"
                      />
                    </div>
                  </div>
                )}
              </form>

              {/* Public Shortening Result */}
              {recentShortened && (
                <div className="result-box">
                  <div className="result-content">
                    <div className="result-title">Short link is ready!</div>
                    <a href={recentShortened.shortUrl} target="_blank" rel="noopener noreferrer" className="result-link">
                      <span>{recentShortened.shortUrl}</span>
                      <ExternalLink size={14} />
                    </a>
                    <div style={{ fontSize: '0.8rem', color: 'var(--text-secondary)', marginTop: '4px' }}>
                      Redirecting to: <span style={{ fontFamily: 'monospace' }}>{recentShortened.longUrl}</span>
                    </div>
                  </div>
                  <button onClick={() => handleCopyLink(recentShortened.shortUrl)} className="btn btn-secondary">
                    <Copy size={16} />
                    <span>Copy</span>
                  </button>
                </div>
              )}
            </div>
          </section>

          {/* Features Grid */}
          <section id="features" className="features-container">
            <h2 style={{ textAlign: 'center', fontFamily: 'var(--font-display)', fontWeight: 800, fontSize: '2rem' }}>
              Built for speed. Optimized for tracking.
            </h2>
            <div className="features-grid-3">
              <div className="feature-item-card">
                <div className="feature-icon-box">
                  <Zap size={20} />
                </div>
                <h3 className="feature-card-title">Instant Redirection</h3>
                <p className="feature-card-desc">
                  Powered by a Spring Boot redirect engine capturing client parameters asynchronously, ensuring redirections happen in milliseconds.
                </p>
              </div>

              <div className="feature-item-card">
                <div className="feature-icon-box">
                  <Shield size={20} />
                </div>
                <h3 className="feature-card-title">Secured Accounts</h3>
                <p className="feature-card-desc">
                  Your connections are secured using JWT tokens, dual-token access/refresh authentication, and password encryption.
                </p>
              </div>

              <div className="feature-item-card">
                <div className="feature-icon-box">
                  <Activity size={20} />
                </div>
                <h3 className="feature-card-title">Realtime Analytics</h3>
                <p className="feature-card-desc">
                  Log in to track click-through numbers, expiration dates, custom aliases, and manage your shortened URLs on the fly.
                </p>
              </div>
            </div>
          </section>
        </main>
      ) : (
        // --- AUTHENTICATED DASHBOARD VIEW ---
        <main className="dashboard-container" style={{ flex: 1 }}>
          <div className="dashboard-header">
            <div className="dashboard-user-greeting">
              <h2>Workspace Console</h2>
              <p>Signed in as <span style={{ fontWeight: 600, color: 'var(--accent-primary)' }}>{email}</span></p>
            </div>
            
            <button onClick={() => { setView('landing'); setRecentShortened(null); }} className="btn btn-secondary">
              <ChevronLeft size={16} />
              <span>Back to Home</span>
            </button>
          </div>

          {/* Analytics Statistics Panel */}
          <section className="stats-grid">
            <div className="stat-card">
              <div className="stat-icon">
                <Layers size={22} />
              </div>
              <div className="stat-info">
                <span className="stat-value">{totalElements}</span>
                <span className="stat-label">Total URLs</span>
              </div>
            </div>

            <div className="stat-card">
              <div className="stat-icon">
                <Activity size={22} />
              </div>
              <div className="stat-info">
                <span className="stat-value">{totalClicks}</span>
                <span className="stat-label">Total Clicks</span>
              </div>
            </div>

            <div className="stat-card">
              <div className="stat-icon">
                <CheckCircle size={22} />
              </div>
              <div className="stat-info">
                <span className="stat-value">
                  {totalElements > 0 ? (totalClicks / totalElements).toFixed(1) : 0}
                </span>
                <span className="stat-label">Avg. Clicks/Link</span>
              </div>
            </div>
          </section>

          {/* Dashboard Main layout: Shortener panel at top, URL listing below */}
          <div className="dashboard-grid">
            {/* Create Short URL card */}
            <div className="content-card">
              <h3 className="card-title" style={{ marginBottom: '18px' }}>Create New Short URL</h3>
              
              <form onSubmit={handleShorten}>
                <div className="shorten-form-group">
                  <div className="input-field-wrapper">
                    <Compass size={18} className="input-icon" />
                    <input 
                      type="text" 
                      placeholder="Destination Long URL (e.g. https://mysite.com/deep/page)..." 
                      value={longUrl}
                      onChange={(e) => setLongUrl(e.target.value)}
                      className="text-input"
                      required
                    />
                  </div>
                  
                  <button type="submit" disabled={shortenLoading} className="btn btn-primary" style={{ padding: '14px 28px' }}>
                    {shortenLoading ? (
                      <Activity size={18} style={{ animation: 'spin 1s linear infinite' }} />
                    ) : (
                      <>
                        <Plus size={18} />
                        <span>Shorten</span>
                      </>
                    )}
                  </button>
                </div>

                <div className="optional-configs" style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', borderTop: 'none', marginTop: '8px', paddingTop: '0px' }}>
                  <div className="config-group">
                    <span className="config-label">Custom Alias (Optional)</span>
                    <input 
                      type="text" 
                      placeholder="e.g. workspace-doc"
                      value={customAlias}
                      onChange={(e) => setCustomAlias(e.target.value)}
                      className="config-input"
                    />
                  </div>
                  <div className="config-group">
                    <span className="config-label">Expiration Date (Optional)</span>
                    <input 
                      type="datetime-local" 
                      value={expirationDate}
                      onChange={(e) => setExpirationDate(e.target.value)}
                      className="config-input"
                    />
                  </div>
                </div>
              </form>
            </div>

            {/* URL List card */}
            <div className="content-card">
              <div className="card-header-actions">
                <h3 className="card-title">Your Shortened URLs ({totalElements})</h3>
                
                <div className="search-filter-row">
                  <div className="input-field-wrapper">
                    <Search size={16} className="input-icon" style={{ left: '12px' }} />
                    <input 
                      type="text" 
                      placeholder="Search links..." 
                      value={searchQuery}
                      onChange={(e) => setSearchQuery(e.target.value)}
                      className="text-input"
                      style={{ padding: '10px 12px 10px 38px', borderRadius: '10px', fontSize: '0.85rem' }}
                    />
                  </div>
                </div>
              </div>

              {dashboardLoading ? (
                <div className="empty-placeholder">
                  <Activity size={32} style={{ animation: 'spin 1.5s linear infinite', color: 'var(--accent-primary)' }} />
                  <div className="empty-placeholder-title">Loading Links...</div>
                </div>
              ) : urls.length === 0 ? (
                <div className="empty-placeholder">
                  <Inbox size={32} />
                  <div className="empty-placeholder-title">No URLs found</div>
                  <p style={{ fontSize: '0.85rem' }}>Create your first shortened link using the panel above!</p>
                </div>
              ) : (
                <div className="url-list">
                  {urls.map(url => (
                    <div key={url.id} className="url-item">
                      <div className="url-item-details">
                        <div className="url-item-title">
                          <a href={url.shortUrl} target="_blank" rel="noopener noreferrer" className="short-link">
                            {url.shortUrl}
                          </a>
                          <span className="alias-badge">{url.shortCode}</span>
                        </div>

                        {editingId === url.id ? (
                          <div style={{ display: 'flex', gap: '8px', marginTop: '6px', alignItems: 'center' }}>
                            <input 
                              type="text"
                              value={editLongUrl}
                              onChange={(e) => setEditLongUrl(e.target.value)}
                              className="config-input"
                              style={{ flex: 1, padding: '6px 12px' }}
                              required
                            />
                            <button 
                              onClick={() => handleUpdateUrl(url.id)} 
                              disabled={editLoading}
                              className="btn btn-primary" 
                              style={{ padding: '6px 10px' }}
                            >
                              {editLoading ? <Activity size={14} style={{ animation: 'spin 1s linear' }} /> : <Check size={14} />}
                            </button>
                            <button 
                              onClick={() => { setEditingId(null); setEditLongUrl(''); }} 
                              className="btn btn-secondary" 
                              style={{ padding: '6px 10px' }}
                            >
                              <X size={14} />
                            </button>
                          </div>
                        ) : (
                          <span className="long-url" title={url.longUrl}>{url.longUrl}</span>
                        )}

                        <div className="url-meta">
                          <span className="meta-icon-text">
                            <Clock size={12} />
                            <span>Created: {new Date(url.createdAt).toLocaleDateString()}</span>
                          </span>
                          
                          {url.expirationDate && (
                            <span className="meta-icon-text" style={{ color: 'var(--warning)' }}>
                              <Calendar size={12} />
                              <span>Expires: {new Date(url.expirationDate).toLocaleDateString()}</span>
                            </span>
                          )}
                        </div>
                      </div>

                      <div className="url-actions">
                        <div className="click-badge" title="Total clicks redirected">
                          <Activity size={12} />
                          <span>{url.clicks} clicks</span>
                        </div>

                        <button 
                          onClick={() => handleCopyLink(url.shortUrl)} 
                          className="btn-icon" 
                          title="Copy Short URL"
                        >
                          <Copy size={14} />
                        </button>

                        <button 
                          onClick={() => { setEditingId(url.id); setEditLongUrl(url.longUrl); }} 
                          className="btn-icon" 
                          title="Edit Destination Link"
                        >
                          <Edit2 size={14} />
                        </button>

                        <button 
                          onClick={() => handleDeleteUrl(url.id)} 
                          className="btn-icon btn-danger" 
                          title="Delete Short URL"
                          style={{ border: 'none' }}
                        >
                          <Trash2 size={14} />
                        </button>
                      </div>
                    </div>
                  ))}
                </div>
              )}

              {/* Pagination controls */}
              {totalPages > 1 && (
                <div className="pagination">
                  <button 
                    onClick={() => setCurrentPage(prev => Math.max(0, prev - 1))}
                    disabled={currentPage === 0}
                    className="btn-icon"
                  >
                    <ChevronLeft size={16} />
                  </button>
                  <span className="page-num">Page {currentPage + 1} of {totalPages}</span>
                  <button 
                    onClick={() => setCurrentPage(prev => Math.min(totalPages - 1, prev + 1))}
                    disabled={currentPage === totalPages - 1}
                    className="btn-icon"
                  >
                    <ChevronRight size={16} />
                  </button>
                </div>
              )}
            </div>
          </div>
        </main>
      )}

      {/* Footer */}
      <footer className="main-footer">
        <div>© 2026 NanoUrl Shortener Console. Built with React & Spring Boot. All rights reserved.</div>
      </footer>

      {/* Auth Modal (Overlay) */}
      {showAuthModal && (
        <div className="auth-overlay">
          <div className="auth-modal">
            <button onClick={() => setShowAuthModal(false)} className="btn-icon auth-close">
              <X size={16} />
            </button>

            <div className="auth-header">
              <h3 className="auth-title">
                {authMode === 'login' ? 'Welcome Back' : 'Get Started'}
              </h3>
              <p className="auth-desc">
                {authMode === 'login' 
                  ? 'Access your shortener dashboard console' 
                  : 'Register a new account to track links and alias limits'}
              </p>
            </div>

            <form onSubmit={handleAuthSubmit} className="auth-form">
              <div className="auth-input-group">
                <span className="config-label">Email Address</span>
                <div className="input-field-wrapper">
                  <User size={16} className="input-icon" style={{ left: '12px' }} />
                  <input 
                    type="email" 
                    placeholder="name@company.com" 
                    value={authEmail}
                    onChange={(e) => setAuthEmail(e.target.value)}
                    className="text-input"
                    style={{ paddingLeft: '38px' }}
                    required
                  />
                </div>
              </div>

              <div className="auth-input-group">
                <span className="config-label">Password</span>
                <div className="input-field-wrapper">
                  <Key size={16} className="input-icon" style={{ left: '12px' }} />
                  <input 
                    type="password" 
                    placeholder="Enter password..." 
                    value={authPassword}
                    onChange={(e) => setAuthPassword(e.target.value)}
                    className="text-input"
                    style={{ paddingLeft: '38px' }}
                    required
                  />
                </div>
              </div>

              <button type="submit" disabled={authLoading} className="btn btn-primary" style={{ justifyContent: 'center', padding: '12px', marginTop: '10px' }}>
                {authLoading ? (
                  <Activity size={18} style={{ animation: 'spin 1s linear infinite' }} />
                ) : (
                  <span>{authMode === 'login' ? 'Sign In' : 'Sign Up'}</span>
                )}
              </button>
            </form>

            <div className="auth-footer">
              <span>
                {authMode === 'login' 
                  ? "Don't have an account?" 
                  : 'Already registered?'}
              </span>{' '}
              <button 
                onClick={() => setAuthMode(authMode === 'login' ? 'signup' : 'login')} 
                className="auth-footer-btn"
              >
                {authMode === 'login' ? 'Create one now' : 'Sign in here'}
              </button>
            </div>
          </div>
        </div>
      )}

      {/* Toast notifications container */}
      <div className="toast-container">
        {toasts.map(toast => (
          <div key={toast.id} className={`toast ${toast.type}`}>
            <CheckCircle size={16} />
            <span>{toast.message}</span>
          </div>
        ))}
      </div>
    </div>
  );
}
