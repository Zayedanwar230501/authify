// const EmailVerify = ()=>{
//     return(
//      <div>Email Verify</div>
//     )
// }
// export default EmailVerify 

import React from 'react';

const EmailVerify = () => {
  return (
    <div className="d-flex justify-content-center align-items-center vh-100 bg-light">
      <div className="card p-4 shadow-sm text-center" style={{ width: '100%', maxWidth: '400px' }}>
        <i className="bi bi-patch-check-fill text-success fs-1 mb-3"></i>
        <h3 className="mb-2">Email Verified!</h3>
        <p className="text-muted mb-4">Your email has been successfully verified. You can now log in to your account.</p>
        <a href="/login" className="btn btn-success w-100">
          Go to Login <i className="bi bi-arrow-right ms-2"></i>
        </a>
      </div>
    </div>
  );
};

export default EmailVerify;
