import React, { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';
import ErrorMessage from '../../components/ErrorMessage/ErrorMessage';
import { extractApiErrorMessage } from '../../utils/formatters';

export default function Register() {
  const { register, loading } = useAuth();
  const navigate = useNavigate();
  const [fullName, setFullName] = useState('');
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    if (password.length < 8) {
      setError('Password must be at least 8 characters.');
      return;
    }
    try {
      await register(fullName, email, password);
      navigate('/dashboard', { replace: true });
    } catch (err) {
      setError(extractApiErrorMessage(err, 'Unable to register account.'));
    }
  };

  return (
    <div className="auth-page">
      <div className="auth-card">
        <div className="mb-4">
          <div className="fw-bold fs-5 text-dark">AdsInsights</div>
          <h1 className="h4 fw-bold mt-2 mb-1">Create your account</h1>
          <p className="text-secondary small mb-0">
            Includes a Demo Mode Google Ads dataset stored in MySQL for immediate exploration.
          </p>
        </div>

        <ErrorMessage message={error} />

        <form onSubmit={handleSubmit}>
          <div className="mb-3">
            <label htmlFor="reg-name" className="form-label small fw-medium">
              Full Name
            </label>
            <input
              id="reg-name"
              type="text"
              className="form-control"
              placeholder="Aarav Sharma"
              value={fullName}
              onChange={(e) => setFullName(e.target.value)}
              required
              minLength={2}
            />
          </div>

          <div className="mb-3">
            <label htmlFor="reg-email" className="form-label small fw-medium">
              Email address
            </label>
            <input
              id="reg-email"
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
            <label htmlFor="reg-password" className="form-label small fw-medium">
              Password
            </label>
            <input
              id="reg-password"
              type="password"
              className="form-control"
              placeholder="Minimum 8 characters"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              required
              minLength={8}
              autoComplete="new-password"
            />
          </div>

          <button
            type="submit"
            className="btn btn-primary w-100 fw-medium py-2"
            disabled={loading}
          >
            {loading ? 'Creating account...' : 'Create Account'}
          </button>
        </form>

        <div className="mt-4 pt-3 border-top text-center small text-secondary">
          Already have an account?{' '}
          <Link to="/login" className="text-primary fw-medium text-decoration-none">
            Sign in
          </Link>
        </div>
      </div>
    </div>
  );
}
