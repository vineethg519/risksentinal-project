import io
import unittest
from unittest.mock import patch
from sentinel_brain import fetch_snapshot

class BrainTest(unittest.TestCase):
    def test_reads_current_contract_and_timeout(self):
        payload=b'{"input":{},"assessment":{"policyVersion":"v1","severity":"LOW","riskScore":0,"reasons":[],"recommendation":"monitor"}}'
        with patch('sentinel_brain.urlopen', return_value=io.BytesIO(payload)) as request:
            result=fetch_snapshot('http://localhost:8080/', timeout=3)
            request.assert_called_once_with('http://localhost:8080/api/v1/sentinel/risk-snapshot', timeout=3)
            self.assertEqual(result['assessment']['severity'],'LOW')
    def test_rejects_unsupported_contract(self):
        for payload in (b'{}',b'[]',b'{"input":{},"assessment":{}}',b'bad json'):
            with patch('sentinel_brain.urlopen', return_value=io.BytesIO(payload)):
                with self.assertRaises(ValueError): fetch_snapshot('http://localhost:8080')
    def test_rejects_non_http_url(self):
        with self.assertRaises(ValueError): fetch_snapshot('file:///etc/passwd')
    def test_propagates_network_error(self):
        with patch('sentinel_brain.urlopen', side_effect=OSError('offline')):
            with self.assertRaises(OSError): fetch_snapshot('http://localhost:8080')

if __name__ == '__main__': unittest.main()
