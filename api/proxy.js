export default async function handler(req, res) {
  // Get the backend URL from environment variables (defaults to local Spring Boot url)
  const backendUrl = process.env.BACKEND_URL || 'http://localhost:8080';
  
  // Extract path from query params
  const { path } = req.query;
  const targetUrl = `${backendUrl}/api/${path || ''}`;
  
  console.log(`Proxying request: ${req.method} ${req.url} -> ${targetUrl}`);
  
  // Prepare headers to forward
  const headers = { ...req.headers };
  // Remove host header to avoid SSL/routing issues on the target host
  delete headers.host;
  // Remove content-length to let fetch recalculate it automatically
  delete headers['content-length'];
  delete headers['connection'];
  delete headers['keep-alive'];
  
  const options = {
    method: req.method,
    headers: headers,
  };
  
  // Forward request body if applicable
  if (req.method !== 'GET' && req.method !== 'HEAD' && req.body) {
    options.body = typeof req.body === 'object' ? JSON.stringify(req.body) : req.body;
  }
  
  try {
    const response = await fetch(targetUrl, options);
    
    // Set response headers
    for (const [key, value] of response.headers.entries()) {
      if (key.toLowerCase() !== 'transfer-encoding') {
        res.setHeader(key, value);
      }
    }
    
    // Send status
    res.status(response.status);
    
    // Read and send response body
    const contentType = response.headers.get('content-type') || '';
    if (contentType.includes('application/json')) {
      const json = await response.json();
      res.json(json);
    } else {
      const text = await response.text();
      res.send(text);
    }
  } catch (error) {
    console.error('Proxy Error:', error);
    res.status(500).json({ 
      error: 'Proxy Error', 
      message: 'Could not connect to the backend server.',
      details: error.message 
    });
  }
}
