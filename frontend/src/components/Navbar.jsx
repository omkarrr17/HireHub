import { Link, NavLink, useNavigate, useLocation } from 'react-router-dom';
import { useEffect, useState } from 'react';
import { logoutUser } from '../services/authService';
import './Navbar.css';

function Navbar() {
    const navigate = useNavigate();
    const location = useLocation();

    const [isLoggedIn, setIsLoggedIn] = useState(
        Boolean(localStorage.getItem('token'))
    );

    useEffect(() => {
        const checkLogin = () => {
            setIsLoggedIn(Boolean(localStorage.getItem('token')));
        };

        checkLogin();

        window.addEventListener('storage', checkLogin);

        return () => {
            window.removeEventListener('storage', checkLogin);
        };
    }, [location.pathname]);

    const handleLogout = () => {
        logoutUser();
        setIsLoggedIn(false);
        navigate('/');
    };

    return (
        <header className="navbar">

            <Link className="brand" to="/">
                Hire<span>Hub</span>.
            </Link>

            <nav>
                <NavLink to="/">Home</NavLink>

                <Link to="/#featured-jobs">
                    Find Jobs
                </Link>

                <Link to="/#categories-section">
                    Categories
                </Link>

                <Link to="/#employer-section">
                    For Employers
                </Link>
            </nav>

            <div className="nav-actions">
                {isLoggedIn ? (
                    <button
                        className="logout-btn"
                        onClick={handleLogout}
                    >
                        Logout
                    </button>
                ) : (
                    <>
                        <Link to="/login" className="login-btn">
                            Login
                        </Link>

                        <Link to="/register" className="register-btn">
                            Register
                        </Link>
                    </>
                )}
            </div>

        </header>
    );
}

export default Navbar;