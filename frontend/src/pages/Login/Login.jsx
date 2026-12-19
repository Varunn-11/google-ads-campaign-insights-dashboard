import React, { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';
import ErrorMessage from '../../components/ErrorMessage/ErrorMessage';
import { extractApiErrorMessage } from '../../utils/formatters';

export default function Login() {
  const { login, loading } = useAuth();
  const navigate = useNavigate();
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    try {
      await login(email, password);
      navigate('/dashboard', { replace: true });
    } catch (err) {
      setError(extractApiErrorMessage(err, 'Invalid email or password.'));
    }
  };

  return (
    <div className="auth-page">
      <div className="auth-card">
        <div className="mb-4">
          <div className="fw-bold fs-5 text-dark">AdsInsights</div>
          <h1 className="h4 fw-bold mt-2 mb-1">Sign in to your account</h1>
          <p className="text-secondary small mb-0">
            Access your Google Ads campaign analytics and synchronization console.
          </p>
        </div>

        <ErrorMessage message={error} />

        <form onSubmit={handleSubmit}>
          <div className="mb-3">
            <label htmlFor="login-email" className="form-label small fw-medium">
              Email address
            </label>
            <input
              id="login-email"
              type="email"
              className="form-control"
              placeholder="name@company.com"
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              required
              autoComplete="email"
            />
          </div>

          <div className="mb-4">
            <label htmlFor="login-password" className="form-label small fw-medium">
              Password
            </label>
            <input
              id="login-password"
              type="password"
              className="form-control"
              placeholder="Enter your password"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              required
              autoComplete="current-password"
            />
          </div>

          <button
            type="submit"
            className="btn btn-primary w-100 fw-medium py-2"
            disabled={loading}
          >
            {loading ? 'Signing in...' : 'Sign In'}
          </button>
        </form>

        <div className="mt-4 pt-3 border-top text-center small text-secondary">
          New to AdsInsights?{' '}
          <Link to="/register" className="text-primary fw-medium text-decoration-none">
            Create an account
          </Link>
        </div>
      </div>
    </div>
  );
}
