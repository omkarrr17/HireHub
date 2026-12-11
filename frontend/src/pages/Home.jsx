import { useMemo, useState, useEffect } from 'react';
import { Link, useLocation } from 'react-router-dom';
import './Home.css';

const jobs = [
    {
        id: 1,
        title: 'Java Backend Developer',
        company: 'Tech Solutions',
        location: 'Mumbai',
        type: 'Full Time',
        salary: '₹4–7 LPA',
        category: 'Development',
    },
    {
        id: 2,
        title: 'Frontend Developer',
        company: 'Digital Labs',
        location: 'Pune',
        type: 'Full Time',
        salary: '₹3–6 LPA',
        category: 'Development',
    },
    {
        id: 3,
        title: 'Data Analyst',
        company: 'Analytics Hub',
        location: 'Bangalore',
        type: 'Full Time',
        salary: '₹4–8 LPA',
        category: 'Data & Analytics',
    },
];

const categories = [
    { name: 'Development', icon: '⌘', count: '120+ Jobs' },
    { name: 'Data & Analytics', icon: '▥', count: '85+ Jobs' },
    { name: 'Design', icon: '✦', count: '60+ Jobs' },
    { name: 'Marketing', icon: '↗', count: '45+ Jobs' },
];

function Home() {
    const [searchTerm, setSearchTerm] = useState('');
    const [selectedCategory, setSelectedCategory] = useState('All');
    const location = useLocation();

    useEffect(() => {
        if (location.hash) {
            const sectionId = decodeURIComponent(location.hash.substring(1));

            requestAnimationFrame(() => {
                document.getElementById(sectionId)?.scrollIntoView({
                    behavior: 'smooth',
                });
            });
        }
    }, [location.pathname, location.hash]);

    const filteredJobs = useMemo(() => {
        return jobs.filter((job) => {
            const matchesSearch = [
                job.title,
                job.company,
                job.location,
            ].some((value) =>
                value.toLowerCase().includes(searchTerm.toLowerCase())
            );

            const matchesCategory =
                selectedCategory === 'All' ||
                job.category === selectedCategory;

            return matchesSearch && matchesCategory;
        });
    }, [searchTerm, selectedCategory]);

    const handleSearch = (event) => {
        event.preventDefault();
        document.getElementById('featured-jobs')?.scrollIntoView({
            behavior: 'smooth',
        });
    };

    return (
        <main className="home-page">

            {/* Hero Section */}
            <section className="home-hero">
                <div className="hero-container">

                    <div className="hero-content">
                        <span className="hero-eyebrow">
                            YOUR CAREER, YOUR FUTURE
                        </span>

                        <h1>
                            Find the job
                            <br />
                            that <span>moves you</span>
                            <br />
                            <span>forward.</span>
                        </h1>

                        <p className="hero-description">
                            Discover opportunities, connect with great
                            companies and take the next step in your
                            professional journey.
                        </p>

                        <form className="hero-search" onSubmit={handleSearch}>
                            <span className="search-icon">⌕</span>

                            <input
                                type="text"
                                placeholder="Job title, company or location"
                                value={searchTerm}
                                onChange={(event) =>
                                    setSearchTerm(event.target.value)
                                }
                            />

                            <button type="submit">
                                Search Jobs
                            </button>
                        </form>

                        <p className="hero-note">
                            Explore opportunities and find your next career move.
                        </p>
                    </div>

                    <div className="hero-visual">
                        <div className="hero-decoration decoration-one"></div>
                        <div className="hero-decoration decoration-two"></div>

                        <div className="hero-card">
                            <div className="hero-card-top">
                                <span className="hero-card-label">
                                    CAREER OPPORTUNITY
                                </span>
                                <span className="hero-card-symbol">✦</span>
                            </div>

                            <div className="hero-card-illustration">
                                <div className="illustration-circle">
                                    <div className="illustration-person">
                                        <div className="person-head"></div>
                                        <div className="person-body"></div>
                                    </div>
                                </div>
                                <div className="illustration-line line-one"></div>
                                <div className="illustration-line line-two"></div>
                                <div className="illustration-line line-three"></div>
                            </div>

                            <div className="hero-card-footer">
                                <div>
                                    <strong>Your next chapter</strong>
                                    <p>Starts with one opportunity.</p>
                                </div>
                                <span className="hero-arrow">↗</span>
                            </div>
                        </div>

                        <div className="floating-card">
                            <span className="floating-icon">✓</span>
                            <div>
                                <strong>Find your fit</strong>
                                <p>Discover new opportunities</p>
                            </div>
                        </div>
                    </div>

                </div>
            </section>

            {/* Statistics */}
            <section className="home-stats">
                <div className="stats-container">
                    <div className="stat-item">
                        <h2>500+</h2>
                        <p>Job Opportunities</p>
                    </div>

                    <div className="stat-item">
                        <h2>100+</h2>
                        <p>Partner Companies</p>
                    </div>

                    <div className="stat-item">
                        <h2>50+</h2>
                        <p>Job Categories</p>
                    </div>

                    <div className="stat-item">
                        <h2>24/7</h2>
                        <p>Career Access</p>
                    </div>
                </div>
            </section>

            {/* Categories */}
            <section className="categories-section" id="categories-section">
                <div className="section-heading">
                    <div>
                        <span className="section-eyebrow">EXPLORE BY INTEREST</span>
                        <h2>Browse job categories</h2>
                        <p>Find opportunities that match your skills.</p>
                    </div>
                </div>

                <div className="category-grid">
                    {categories.map((category) => (
                        <button
                            className={`category-card ${
                                selectedCategory === category.name
                                    ? 'category-active'
                                    : ''
                            }`}
                            key={category.name}
                            onClick={() => {
                                setSelectedCategory(category.name);
                                document.getElementById('featured-jobs')?.scrollIntoView({
                                    behavior: 'smooth',
                                });
                            }}
                        >
                            <span className="category-icon">
                                {category.icon}
                            </span>

                            <span className="category-name">
                                {category.name}
                            </span>

                            <span className="category-count">
                                {category.count}
                            </span>

                            <span className="category-arrow">↗</span>
                        </button>
                    ))}
                </div>
            </section>

            {/* Featured Jobs */}
            <section className="jobs-section" id="featured-jobs">
                <div className="section-heading jobs-heading">
                    <div>
                        <span className="section-eyebrow">FIND YOUR NEXT ROLE</span>
                        <h2>Featured Jobs</h2>
                        <p>Explore opportunities on HireHub.</p>
                    </div>

                    <button
                        className="clear-filter"
                        onClick={() => {
                            setSelectedCategory('All');
                            setSearchTerm('');
                        }}
                    >
                        Clear filters
                    </button>
                </div>

                <div className="job-filters">
                    {['All', 'Development', 'Data & Analytics', 'Design', 'Marketing'].map(
                        (category) => (
                            <button
                                key={category}
                                className={`filter-button ${
                                    selectedCategory === category
                                        ? 'filter-active'
                                        : ''
                                }`}
                                onClick={() => setSelectedCategory(category)}
                            >
                                {category}
                            </button>
                        )
                    )}
                </div>

                <div className="job-grid">
                    {filteredJobs.length > 0 ? (
                        filteredJobs.map((job) => (
                            <article className="job-card" key={job.id}>
                                <div className="job-card-top">
                                    <div className="company-logo">
                                        {job.company.charAt(0)}
                                    </div>

                                    <span className="job-type">
                                        {job.type}
                                    </span>
                                </div>

                                <h3>{job.title}</h3>
                                <p className="company-name">{job.company}</p>

                                <div className="job-details">
                                    <span>⌖ {job.location}</span>
                                    <strong>{job.salary}</strong>
                                </div>

                                <div className="job-card-bottom">
                                    <span className="job-category">
                                        {job.category}
                                    </span>

                                    <Link to="/login" className="job-link">
                                        View Opportunity <span>↗</span>
                                    </Link>
                                </div>
                            </article>
                        ))
                    ) : (
                        <div className="no-jobs">
                            <h3>No matching jobs found</h3>
                            <p>Try another keyword or clear your filters.</p>
                            <button
                                onClick={() => {
                                    setSearchTerm('');
                                    setSelectedCategory('All');
                                }}
                            >
                                Show all jobs
                            </button>
                        </div>
                    )}
                </div>
            </section>

            {/* Employer CTA */}
            <section className="employer-section" id="employer-section">
                <div className="employer-content">
                    <span className="section-eyebrow">FOR EMPLOYERS</span>
                    <h2>Find the right talent for your team.</h2>
                    <p>
                        Connect with skilled professionals and discover
                        candidates who can help your business grow.
                    </p>
                    <Link to="/register" className="employer-button">
                        Get Started <span>↗</span>
                    </Link>
                </div>

                <div className="employer-decoration">Hire.</div>
            </section>

        </main>
    );
}

export default Home;