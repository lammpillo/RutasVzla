const jsreport = require('jsreport')();

jsreport.init()
    .then(() => console.log('jsreport listo en http://localhost:5488'))
    .catch((err) => console.error(err));