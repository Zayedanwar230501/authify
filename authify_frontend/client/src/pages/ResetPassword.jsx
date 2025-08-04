// const ResetPassword = ()=>{
//     return(
//          <div>ResetPassword</div>
//     )
// }
// export default ResetPassword;


import React from 'react';

const ResetPassword = () => {
  return (
    <div className="d-flex justify-content-center align-items-center vh-100 bg-light">
      <div className="card p-4 shadow-sm" style={{ width: '100%', maxWidth: '400px' }}>
        <h3 className="text-center mb-3">Reset Your Password</h3>
        <p className="text-muted text-center mb-4">
          Enter your email address and we’ll send you a link to reset your password.
        </p>

        <form>
          <div className="mb-3">
            <label htmlFor="email" className="form-label">Email address</label>
            <input
              type="email"
              className="form-control"
              id="email"
              placeholder="Enter your email"
              required
            />
          </div>

          <button type="submit" className="btn btn-primary w-100">
            Send Reset Link <i className="bi bi-envelope-arrow-up ms-2"></i>
          </button>
        </form>

        <div className="text-center mt-3">
          <a href="/login" className="text-decoration-none">Back to Login</a>
        </div>
      </div>
    </div>
  );
};

export default ResetPassword;
