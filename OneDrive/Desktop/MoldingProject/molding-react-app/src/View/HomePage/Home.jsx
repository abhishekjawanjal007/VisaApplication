export default function Home() {
  return (
    <div className="min-h-screen bg-white-100 flex flex-col">

      {/* Navbar */}
      <nav className="w-full bg-white shadow-md py-4 px-8 flex justify-between items-center">
        <h1 className="text-2xl font-bold text-blue-600">Molding Project</h1>
        <div className="flex gap-6">
          <a className="text-gray-700 hover:text-blue-600 cursor-pointer">Home</a>
          <a className="text-gray-700 hover:text-blue-600 cursor-pointer">About</a>
          <a className="text-gray-700 hover:text-blue-600 cursor-pointer">Contact</a>
        </div>
      </nav>

      {/* Hero Section */}
      <header className="flex-1 flex items-center justify-center text-center px-6">
        <div>
          <h2 className="text-5xl font-extrabold text-gray-800 mb-4">
            Welcome to Your Molding Dashboard
          </h2>
          <p className="text-gray-600 text-lg max-w-2xl mx-auto mb-6">
            A modern and fast interface to manage your industrial molding machines,
            reports, analytics, and real-time monitoring.
          </p>

          <button className="px-6 py-3 bg-blue-600 text-white rounded-lg hover:bg-blue-700 transition">
            Get Started
          </button>
        </div>
      </header>

      {/* Footer */}
      <footer className="text-center py-4 text-gray-500 text-sm">
        © {new Date().getFullYear()} Molding Project. All rights reserved.
      </footer>

    </div>
  );
}
