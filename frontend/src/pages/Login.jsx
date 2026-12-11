import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { loginUser } from '../services/authService';
import './Login.css';

function Login() {
    const navigate = useNavigate();

    const [formData, setFormData] = useState({
        email: '',
        password: '',
    });

    const [showPassword, setShowPassword] = useState(false);
    const [errors, setErrors] = useState({});
    const [serverError, setServerError] = useState('');
    const [loading, setLoading] = useState(false);

    // Handle input changes
    const handleChange = (event) => {
        const { name, value } = event.target;

        setFormData((previous) => ({
            ...previous,
            [name]: value,
        }));

        setErrors((previous) => ({
            ...previous,
            [name]: '',
        }));

        setServerError('');
    };

    // Validate login form
    const validateForm = () => {
        const newErrors = {};

        if (!formData.email.trim()) {
            newErrors.email = 'Email address is required';
        } else if (
            !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(formData.email)
        ) {
            newErrors.email = 'Enter a valid email address';
        }

        if (!formData.password) {
            newErrors.password = 'Password is required';
        }

        setErrors(newErrors);

        return Object.keys(newErrors).length === 0;
    };

    // Handle login submission
    const handleSubmit = async (event) => {
        event.preventDefault();

        setServerError('');

        if (!validateForm()) {
            return;
        }

        try {
            setLoading(true);

            // Call Spring Boot login API
            const response = await loginUser({
                email: formData.email.trim(),
                password: formData.password,
            });

            window.dispatchEvent(new Event('storage'));

            // Verify backend response
            if (!response || !response.token || !response.role) {
                throw new Error(
                    'Login response is missing token or role.'
                );
            }

            // Store JWT and user role
            localStorage.setItem('token', response.token);
            localStorage.setItem('role', response.role.toUpperCase());

            // Redirect according to user role
            const role = response.role.toUpperCase();

            if (role === 'CANDIDATE') {
                navigate('/candidate-dashboard', { replace: true });
            } else if (role === 'RECRUITER') {
                navigate('/recruiter-dashboard', { replace: true });
            } else if (role === 'ADMIN') {
                navigate('/admin-dashboard', { replace: true });
            } else {
                localStorage.removeItem('token');
                localStorage.removeItem('role');

                throw new Error('Unrecognized user role: ' + role);
            }

        } catch (error) {
            console.error('Login error:', error);

            const message =
                error.response?.data?.message ||
                error.response?.data?.error ||
                error.message ||
                'Login failed. Please try again.';

            setServerError(
                typeof message === 'string'
                    ? message
                    : 'Login failed. Please check your credentials.'
            );

        } finally {
            setLoading(false);
        }
    };

    return (
        <main className="login-page">
            <div className="login-container">

                {/* LEFT PANEL */}
                <section className="login-info">
                    <div className="login-info-content">

                        <span className="login-eyebrow">
                            WELCOME TO HIREHUB
                        </span>

                        <h1>
                            Your next
                            <br />
                            opportunity
                            <br />
                            starts <span>here.</span>
                        </h1>

                        <p>
                            Sign in to discover opportunities, manage
                            applications and take the next step in your
                            professional journey.
                        </p>

                        <div className="login-benefits">

                            <div className="benefit-item">
                                <span className="benefit-check">✓</span>
                                <span>Discover career opportunities</span>
                            </div>

                            <div className="benefit-item">
                                <span className="benefit-check">✓</span>
                                <span>Track your job applications</span>
                            </div>

                            <div className="benefit-item">
                                <span className="benefit-check">✓</span>
                                <span>Connect with great companies</span>
                            </div>

                        </div>
                    </div>

                    <div className="login-decoration login-decoration-one"></div>
                    <div className="login-decoration login-decoration-two"></div>

                    <span className="login-brand-mark">HireHub.</span>
                </section>

                {/* RIGHT PANEL */}
                <section className="login-form-section">
                    <div className="login-form-wrapper">

                        <div className="login-mobile-brand">
                            Hire<span>Hub.</span>
                        </div>

                        <span className="form-eyebrow">
                            YOUR CAREER JOURNEY
                        </span>

                        <h2>Welcome back!</h2>

                        <p className="login-subtitle">
                            Enter your details to access your account.
                        </p>

                        <form onSubmit={handleSubmit} noValidate>

                            {/* EMAIL */}
                            <div className="form-group">

                                <label htmlFor="email">
                                    Email Address
                                </label>

                                <div className={`input-wrapper ${errors.email ? 'input-error' : ''}`}>

                                    <span className="field-icon">✉</span>

                                    <input
                                        id="email"
                                        type="email"
                                        name="email"
                                        placeholder="Enter your email address"
                                        value={formData.email}
                                        onChange={handleChange}
                                        autoComplete="email"
                                    />

                                </div>

                                {errors.email && (
                                    <span className="error-message">
                                        {errors.email}
                                    </span>
                                )}

                            </div>

                            {/* PASSWORD */}
                            <div className="form-group">

                                <label htmlFor="password">
                                    Password
                                </label>

                                <div className={`input-wrapper ${errors.password ? 'input-error' : ''}`}>

                                    <span className="field-icon">♙</span>

                                    <input
                                        id="password"
                                        type={showPassword ? 'text' : 'password'}
                                        name="password"
                                        placeholder="Enter your password"
                                        value={formData.password}
                                        onChange={handleChange}
                                        autoComplete="current-password"
                                    />

                                    <button
                                        type="button"
                                        className="password-toggle"
                                        onClick={() =>
                                            setShowPassword((previous) => !previous)
                                        }
                                        aria-label={
                                            showPassword
                                                ? 'Hide password'
                                                : 'Show password'
                                        }
                                    >
                                        {showPassword ? 'Hide' : 'Show'}
                                    </button>

                                </div>

                                {errors.password && (
                                    <span className="error-message">
                                        {errors.password}
                                    </span>
                                )}

                            </div>

                            {/* BACKEND ERROR */}
                            {serverError && (
                                <p className="error-message" role="alert">
                                    {serverError}
                                </p>
                            )}

                            {/* SIGN IN BUTTON */}
                            <button
                                type="submit"
                                className="login-submit"
                                disabled={loading}
                            >
                                {loading ? 'Signing In...' : 'Sign In'}
                                {!loading && <span>→</span>}
                            </button>

                        </form>

                        <div className="login-divider">
                            <span>NEW TO HIREHUB?</span>
                        </div>

                        <p className="register-prompt">
                            Don't have an account?
                            <Link to="/register"> Create Account</Link>
                        </p>

                        <p className="login-footer">
                            By signing in, you agree to use HireHub
                            responsibly and professionally.
                        </p>

                    </div>
                </section>

            </div>
        </main>
    );
}

export default Login;