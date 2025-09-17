import React from 'react'

function App() {
  return (
    <div className="min-h-screen bg-gray-50">
      <div className="container mx-auto px-4 py-8">
        <header className="text-center mb-8">
          <h1 className="text-4xl font-bold text-gray-900 mb-2">
            Leftover Recipe App
          </h1>
          <p className="text-lg text-gray-600">
            Turn your leftover ingredients into delicious meals
          </p>
        </header>
        
        <main className="max-w-4xl mx-auto">
          <div className="card text-center">
            <h2 className="text-2xl font-semibold mb-4">Welcome!</h2>
            <p className="text-gray-600">
              The application is ready for development. Start by implementing the ingredient input functionality.
            </p>
          </div>
        </main>
      </div>
    </div>
  )
}

export default App