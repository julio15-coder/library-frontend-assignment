import { useState } from 'react'
import { Routes, Route, useLocation } from 'react-router-dom'
import './App.css'
import LibraryHeader from './Components/LibraryHeader'
import LibraryLogin from './Components/LibraryLogin'
import LibraryMain from './Components/LibraryMain'
import Office from './Components/Office'
import OfficeList from './Components/OfficeList'
import LibraryFooter from './Components/LibraryFooter'

function App() {
  const [refreshKey, setRefreshKey] = useState(0)
  const location = useLocation()
  const isLoginPage = location.pathname === "/"

  return (
    <>
      {!isLoginPage && <LibraryHeader />}

      <Routes>
        <Route path="/" element={<LibraryLogin />} />
        <Route
          path="/offices"
          element={
            <>
              <Office onSaved={() => setRefreshKey(refreshKey + 1)} />
              <OfficeList refreshKey={refreshKey} />
            </>
          }
        />
        <Route path="/main" element={<LibraryMain />} />
      </Routes>

      <LibraryFooter />
    </>
  )
}

export default App