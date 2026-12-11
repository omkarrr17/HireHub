import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { registerUser } from '../services/authService';
import './Register.css';

function Register() {
    const navigate = useNavigate();

    const [formData, setFormData] = useState({
        fullname: '',
        email: '',
        password: '',
        confirmPassword: '',
    });

    const [showPassword, setShowPassword] = useState(false);
    const [showConfirmPassword, setShowConfirmPassword] = useState(false);
    const [errors, setErrors] = useState({});
    const [message, setMessage] = useState('');
    const [loading, setLoading] = useState(false);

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

        setMessage('');
    };

    const validateForm = () => {
        const newErrors = {};

        if (!formData.fullname.trim()) {
            newErrors.fullname = 'Full name is required';
        }

        if (!formData.email.trim()) {
            newErrors.email = 'Email address is required';
        } else if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(formData.email)) {
            newErrors.email = 'Enter a valid email address';
        }

        if (!formData.password) {
            newErrors.password = 'Password is required';
        } else if (formData.password.length < 8) {
            newErrors.password = 'Password must contain at least 8 characters';
        }

        if (!formData.confirmPassword) {
            newErrors.confirmPassword = 'Please confirm your password';
        } else if (formData.password !== formData.confirmPassword) {
            newErrors.confirmPassword = 'Passwords do not match';
        }

        setErrors(newErrors);
        return Object.keys(newErrors).length === 0;
    };

    const handleSubmit = async (event) => {
        event.preventDefault();

        if (!validateForm()) return;

        setLoading(true);
        setMessage('');

        try {
            await registerUser({
                fullName: formData.fullname.trim(),
                email: formData.email.trim(),
                password: formData.password,
            });

            navigate('/login', {
                state: {
                    registrationSuccess: true,
                    email: formData.email.trim(),
                },
            });
        } catch (error) {
            const responseMessage =
                error.response?.data?.message ||
                error.response?.data ||
                'Registration failed. Please try again.';

            setMessage(
                typeof responseMessage === 'string'
                    ? responseMessage
                    : 'Registration failed. Please check your details.'
            );
        } finally {
            setLoading(false);
        }
    };

    return (
        <main className="register-page">
            <div className="register-container">

                <section className="register-info">
                    <div className="register-info-content">
                        <span className="register-eyebrow">
                            JOIN THE HIREHUB COMMUNITY
                        </span>

                        <h1>
                            Build your
                            <br />
                            future with
                            <br />
                            <span>the right</span>
                            <br />
                            opportunity.
                        </h1>

                        <p>
                            Create your account and discover a better way
                            to connect with opportunities and talent.
                        </p>

                        <div className="register-benefits">
                            <div className="register-benefit">
                                <span>✓</span>
                                Discover opportunities
                            </div>
                            <div className="register-benefit">
                                <span>✓</span>
                                Manage your career journey
                            </div>
                            <div className="register-benefit">
                                <span>✓</span>
                                Connect with professionals
                            </div>
                        </div>
                    </div>

                    <div className="register-decoration register-decoration-one"></div>
                    <div className="register-decoration register-decoration-two"></div>
                    <span className="register-brand-mark">HireHub.</span>
                </section>

                <section className="register-form-section">
                    <div className="register-form-wrapper">

                        <div className="register-mobile-brand">
                            Hire<span>Hub.</span>
                        </div>

                        <span className="register-form-eyebrow">
                            GET STARTED TODAY
                        </span>

                        <h2>Create your account</h2>

                        <p className="register-subtitle">
                            Enter your details to become part of HireHub.
                        </p>

                        <form onSubmit={handleSubmit} noValidate>

                            <div className="register-form-group">
                                <label htmlFor="fullname">Full Name</label>
                                <input
                                    id="fullname"
                                    type="text"
                                    name="fullname"
                                    placeholder="Enter your full name"
                                    value={formData.fullname}
                                    onChange={handleChange}
                                    autoComplete="name"
                                />
                                {errors.fullname && (
                                    <span className="register-error">
                                        {errors.fullname}
                                    </span>
                                )}
                            </div>

                            <div className="register-form-group">
                                <label htmlFor="register-email">
                                    Email Address
                                </label>
                                <input
                                    id="register-email"
                                    type="email"
                                    name="email"
                                    placeholder="Enter your email address"
                                    value={formData.email}
                                    onChange={handleChange}
                                    autoComplete="email"
                                />
                                {errors.email && (
                                    <span className="register-error">
                                        {errors.email}
                                    </span>
                                )}
                            </div>

                            <div className="register-form-group">
                                <label htmlFor="register-password">
                                    Password
                                </label>
                                <div className="register-password-wrapper">
                                    <input
                                        id="register-password"
                                        type={showPassword ? 'text' : 'password'}
                                        name="password"
                                        placeholder="Create a password"
                                        value={formData.password}
                                        onChange={handleChange}
                                        autoComplete="new-password"
                                    />
                                    <button
                                        type="button"
                                        className="register-password-toggle"
                                        onClick={() =>
                                            setShowPassword((previous) => !previous)
                                        }
                                    >
                                        {showPassword ? 'Hide' : 'Show'}
                                    </button>
                                </div>
                                {errors.password && (
                                    <span className="register-error">
                                        {errors.password}
                                    </span>
                                )}
                            </div>

                            <div className="register-form-group">
                                <label htmlFor="confirm-password">
                                    Confirm Password
                                </label>
                                <div className="register-password-wrapper">
                                    <input
                                        id="confirm-password"
                                        type={
                                            showConfirmPassword ? 'text' : 'password'
                                        }
                                        name="confirmPassword"
                                        placeholder="Confirm your password"
                                        value={formData.confirmPassword}
                                        onChange={handleChange}
                                        autoComplete="new-password"
                                    />
                                    <button
                                        type="button"
                                        className="register-password-toggle"
                                        onClick={() =>
                                            setShowConfirmPassword(
                                                (previous) => !previous
                                            )
                                        }
                                    >
                                        {showConfirmPassword ? 'Hide' : 'Show'}
                                    </button>
                                </div>
                                {errors.confirmPassword && (
                                    <span className="register-error">
                                        {errors.confirmPassword}
                                    </span>
                                )}
                            </div>

                            {message && (
                                <p className="register-error" role="alert">
                                    {message}
                                </p>
                            )}

                            <button
                                type="submit"
                                className="register-submit"
                                disabled={loading}
                            >
                                {loading ? 'Creating Account...' : 'Create Account'}
                                {!loading && <span>→</span>}
                            </button>

                        </form>

                        <div className="register-divider">
                            <span>ALREADY A MEMBER?</span>
                        </div>

                        <p className="register-login-prompt">
                            Already have an account?
                            <Link to="/login"> Sign In</Link>
                        </p>

                        <p className="register-footer">
                            Join HireHub and take your next career step.
                        </p>

                    </div>
                </section>
            </div>
        </main>
    );
}

export default Register;