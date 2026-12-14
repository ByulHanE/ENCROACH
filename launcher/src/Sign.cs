using System;
using System.IO;
using System.Security.Cryptography;
using System.Text;
using System.Windows;

namespace Encroach.Launcher
{
    /// <summary>업데이트 정보(manifest.json)가 진짜 빌드에서 나온 것인지 열쇠로 확인하는 보험장치.
    /// 서명은 비밀 열쇠(ENCROACH_SIGN_KEY, GitHub 비밀값)로만 만들 수 있고, 런처는 공개 열쇠로 확인만 함.
    /// → 다른 사람·AI 가 가짜/바꿔치기한 파일을 런처로 설치하게 만들 수 없음.</summary>
    static class Sign
    {
        static RSAParameters? key;
        static bool loaded;

        static RSAParameters? Key()
        {
            if (loaded) return key;
            loaded = true;
            try
            {
                var res = Application.GetResourceStream(new Uri("pack://application:,,,/assets/sign/update_key.json"));
                string json;
                using (var r = new StreamReader(res.Stream, Encoding.UTF8)) json = r.ReadToEnd();
                var d = Json.Obj(json);
                key = new RSAParameters { Modulus = Convert.FromBase64String(d.Str("modulus_b64")), Exponent = Convert.FromBase64String(d.Str("exponent_b64")) };
            }
            catch (Exception e) { Log.Error("서명 열쇠를 불러오지 못함", e); key = null; }
            return key;
        }

        /// <summary>런처가 서명 확인을 할 수 있는 상태인지 (열쇠가 들어 있는지).</summary>
        public static bool Enabled => Key() != null;

        public static bool Verify(byte[] data, string signatureBase64)
        {
            var k = Key();
            if (k == null || string.IsNullOrWhiteSpace(signatureBase64)) return false;
            try
            {
                byte[] sig = Convert.FromBase64String(signatureBase64.Trim());
                using (var rsa = new RSACryptoServiceProvider())
                {
                    rsa.ImportParameters(k.Value);
                    return rsa.VerifyData(data, "SHA256", sig);
                }
            }
            catch (Exception e) { Log.Error("서명 확인 실패", e); return false; }
        }

        /// <summary>런처 안의 본보기 서명으로 확인 기능이 제대로 도는지 (자가 점검).</summary>
        public static bool SelfCheck()
        {
            try
            {
                byte[] sample = Read("pack://application:,,,/assets/sign/sample.txt");
                string sig = Encoding.ASCII.GetString(Read("pack://application:,,,/assets/sign/sample.sig"));
                return Verify(sample, sig);
            }
            catch (Exception e) { Log.Error("서명 자가 점검 실패", e); return false; }
        }

        static byte[] Read(string uri)
        {
            var res = Application.GetResourceStream(new Uri(uri));
            using (var ms = new MemoryStream()) { res.Stream.CopyTo(ms); return ms.ToArray(); }
        }
    }
}
