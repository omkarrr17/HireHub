import { useEffect, useState } from 'react';
import { getAllJobs } from '../services/jobService';
import {
    applyForJob,
    getMyApplications
} from '../services/applicationService';
import './CandidateDashboard.css';

function CandidateDashboard() {
    const [jobs, setJobs] = useState([]);
    const [applications, setApplications] = useState([]);

    const [loading, setLoading] = useState(true);
    const [applicationsLoading, setApplicationsLoading] = useState(true);

    const [error, setError] = useState('');
    const [message, setMessage] = useState('');
    const [applyingJob, setApplyingJob] = useState(null);

    useEffect(() => {
        loadDashboard();
    }, []);

    const loadDashboard = async () => {
        try {
            const [jobsResult, applicationsResult] = await Promise.allSettled([
                getAllJobs(),
                getMyApplications()
            ]);

            if (jobsResult.status === 'fulfilled') {
                setJobs(
                    Array.isArray(jobsResult.value) ? jobsResult.value : []
                );
            } else {
                setError('Unable to load available jobs.');
            }

            if (applicationsResult.status === 'fulfilled') {
                setApplications(
                    Array.isArray(applicationsResult.value)
                        ? applicationsResult.value
                        : []
                );
            } else {
                setError('Unable to load your applications.');
            }
        } finally {
            setLoading(false);
            setApplicationsLoading(false);
        }
    };

    const refreshApplications = async () => {
        const data = await getMyApplications();
        setApplications(Array.isArray(data) ? data : []);
    };

    const handleApply = async (jobId) => {
        try {
            setApplyingJob(jobId);
            setMessage('');
            setError('');

            await applyForJob(jobId);
            await refreshApplications();

            setMessage('Application submitted successfully!');
        } catch (err) {
            setError(
                err.response?.data?.message ||
                'Unable to submit application. You may have already applied.'
            );
        } finally {
            setApplyingJob(null);
        }
    };

    const activeJobs = jobs.filter(
        (job) => job.status?.toUpperCase() === 'ACTIVE'
    );

    const acceptedCount = applications.filter(
        (application) =>
            application.status?.toUpperCase() === 'ACCEPTED'
    ).length;

    const appliedJobIds = new Set(
        applications.map((application) => String(application.jobId))
    );

    const getStatusClass = (status) => {
        const value = status?.toUpperCase();

        if (value === 'ACCEPTED') return 'status-accepted';
        if (value === 'REJECTED') return 'status-rejected';

        return 'status-pending';
    };

    const formatDate = (date) => {
        if (!date) return 'Date unavailable';

        const parsedDate = new Date(date);

        if (Number.isNaN(parsedDate.getTime())) {
            return 'Date unavailable';
        }

        return parsedDate.toLocaleDateString('en-IN', {
            day: 'numeric',
            month: 'short',
            year: 'numeric'
        });
    };

    return (
        <main className="candidate-dashboard">

            <section className="candidate-welcome">
                <div>
                    <span className="dashboard-label">
                        CANDIDATE PORTAL
                    </span>

                    <h1>Welcome to HireHub!</h1>

                    <p>
                        Find opportunities, track applications,
                        and take the next step in your career.
                    </p>
                </div>
            </section>

            {/* Dashboard statistics */}

            <section className="candidate-stats">

                <div className="candidate-stat-card">
                    <h3>{loading ? '...' : activeJobs.length}</h3>
                    <p>Available Jobs</p>
                </div>

                <div className="candidate-stat-card">
                    <h3>
                        {applicationsLoading ? '...' : applications.length}
                    </h3>
                    <p>My Applications</p>
                </div>

                <div className="candidate-stat-card">
                    <h3>
                        {applicationsLoading ? '...' : acceptedCount}
                    </h3>
                    <p>Shortlisted / Accepted</p>
                </div>

            </section>

            {message && (
                <div className="candidate-success">
                    {message}
                </div>
            )}

            {error && (
                <div className="candidate-error">
                    {error}
                </div>
            )}

            {/* Job listings */}

            <section className="candidate-content">

                <div className="candidate-section-heading">
                    <div>
                        <h2>Latest Job Opportunities</h2>
                        <p>
                            Explore available jobs and find your next opportunity.
                        </p>
                    </div>
                </div>

                {loading ? (
                    <p className="candidate-loading">
                        Loading available jobs...
                    </p>
                ) : activeJobs.length === 0 ? (
                    <div className="candidate-empty">
                        <h3>No active jobs available</h3>
                        <p>Please check again later.</p>
                    </div>
                ) : (
                    <div className="candidate-job-list">

                        {activeJobs.map((job) => {
                            const alreadyApplied = appliedJobIds.has(
                                String(job.id)
                            );

                            return (
                                <article
                                    className="candidate-job-card"
                                    key={job.id}
                                >

                                    <div className="candidate-job-top">
                                        <div>
                                            <h3>{job.title}</h3>

                                            <p className="candidate-company">
                                                {job.companyName}
                                            </p>
                                        </div>

                                        <span className="candidate-job-status">
                                            {job.status}
                                        </span>
                                    </div>

                                    <p className="candidate-job-description">
                                        {job.description}
                                    </p>

                                    <div className="candidate-job-details">
                                        <span>📍 {job.location}</span>
                                        <span>💼 {job.employmentType}</span>
                                        <span>
                                            💰 ₹{Number(job.salary).toLocaleString('en-IN')}
                                        </span>
                                    </div>

                                    <div className="candidate-job-footer">
                                        <span>
                                            Recruiter: {job.recruiterName}
                                        </span>

                                        <button
                                            onClick={() => handleApply(job.id)}
                                            disabled={
                                                alreadyApplied ||
                                                applyingJob === job.id
                                            }
                                        >
                                            {alreadyApplied
                                                ? 'Already Applied'
                                                : applyingJob === job.id
                                                    ? 'Applying...'
                                                    : 'Apply Now'}
                                        </button>
                                    </div>

                                </article>
                            );
                        })}

                    </div>
                )}

            </section>

            {/* Application tracking */}

            <section className="candidate-applications-section">

                <div className="candidate-section-heading">
                    <div>
                        <h2>My Applications</h2>
                        <p>
                            Track the progress of your job applications.
                        </p>
                    </div>
                </div>

                {applicationsLoading ? (
                    <p className="candidate-loading">
                        Loading your applications...
                    </p>
                ) : applications.length === 0 ? (
                    <div className="candidate-empty">
                        <h3>You haven't applied for any jobs yet</h3>
                        <p>
                            Explore the available jobs above to get started.
                        </p>
                    </div>
                ) : (
                    <div className="candidate-applications-list">

                        {applications.map((application) => (
                            <article
                                className="candidate-application-card"
                                key={application.applicationId}
                            >

                                <div className="candidate-application-info">
                                    <h3>{application.jobTitle}</h3>

                                    <p>{application.companyName}</p>

                                    <span>
                                        Applied on {formatDate(application.appliedAt)}
                                    </span>
                                </div>

                                <div className="candidate-application-status">
                                    <span className={getStatusClass(application.status)}>
                                        {application.status}
                                    </span>
                                </div>

                            </article>
                        ))}

                    </div>
                )}

            </section>

        </main>
    );
}

export default CandidateDashboard;