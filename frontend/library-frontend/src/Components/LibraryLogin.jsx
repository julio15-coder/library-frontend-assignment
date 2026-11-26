import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import LibraryButton from './LibraryButton'

function LibraryLogin() {
  const [userName, setUserName] = useState("");
  const [password, setPassword] = useState("");
  const [email, setEmail] = useState("");
  const [studentId, setStudentId] = useState("");
  const [hasAccount, setHasAccount] = useState(true);


  const navigate = useNavigate();

  function loginCheck() {
    if (userName === "admin" && password === "12345") {
      navigate("/main");
    } else {
      alert("Invalid username or password");
    }
  }

  function signUp() {
    alert("Account created for " + email + " (Student ID: " + studentId + ")");
    setHasAccount(true); 
  }

  function navigateBetweenLoginAndSignUp() {
    setHasAccount(!hasAccount);
   
    setUserName("");
    setPassword("");
    setEmail("");
    setStudentId("");
  }

  return (
    <>
      {hasAccount ? (
        <div style={{ border: "3px solid indigo", padding: "16px", margin: "16px 0" }}>
          <h2>Sign In</h2>

          <label htmlFor="userName">UserName: </label>
          <input
            id="userName"
            type="text"
            placeholder="Enter your username"
            value={userName}
            onChange={(e) => setUserName(e.target.value)}
          />
          <br />

          <label htmlFor="loginPassword">Password: </label>
          <input
            id="loginPassword"
            type="password"
            value={password}
            onChange={(e) => setPassword(e.target.value)}
          />
          <br />

          <LibraryButton buttonLabel="LOGIN" buttonAction={loginCheck} />
          <LibraryButton
            buttonLabel="Don't you have an account?"
            buttonAction={navigateBetweenLoginAndSignUp}
          />
        </div>
      ) : (
        <div style={{ border: "3px solid darkblue", padding: "16px", margin: "16px 0" }}>
          <h2>Sign Up</h2>

          <label htmlFor="studentId">Student ID: </label>
          <input
            id="studentId"
            type="text"
            placeholder="Enter your student ID"
            value={studentId}
            onChange={(e) => setStudentId(e.target.value)}
          />
          <br />

          <label htmlFor="email">Email: </label>
          <input
            id="email"
            type="email"
            value={email}
            onChange={(e) => setEmail(e.target.value)}
          />
          <br />

          <label htmlFor="signupPassword">Password: </label>
          <input
            id="signupPassword"
            type="password"
            value={password}
            onChange={(e) => setPassword(e.target.value)}
          />
          <br />

          <LibraryButton buttonLabel="Create Account" buttonAction={signUp} />
          <LibraryButton
            buttonLabel="Already have an account?"
            buttonAction={navigateBetweenLoginAndSignUp}
          />
        </div>
      )}
    </>
  )
}

export default LibraryLogin
