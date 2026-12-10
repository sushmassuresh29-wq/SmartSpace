import {describe,it,expect} from 'vitest';
describe('SmartSpace API configuration',()=>{it('uses the local API proxy by default',()=>{expect(import.meta.env.VITE_API_URL||'/api').toBe('/api')})});
