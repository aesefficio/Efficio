// IdlePay SDK for .NET apps (.NET 6 or later on Windows, macOS and Linux).
//
// With the user's consent, it shares this device's own internet connection,
// and the app's IdlePay account earns for every full hour the device is
// online. Ship the IdlePay C library with the app: idlepay.dll on Windows,
// libidlepay.so on Linux, libidlepay.dylib on macOS.
//
//     IdlePay.Sdk.Start(new IdlePay.Options { Key = "ipsk_...", DataDir = dir, Consent = true });
//     var state = IdlePay.Sdk.Status();
//     IdlePay.Sdk.Stop();

using System;
using System.Collections.Generic;
using System.Runtime.InteropServices;
using System.Text;
using System.Text.Json;

namespace IdlePay
{
    /// <summary>Options for <see cref="Sdk.Start"/>.</summary>
    public sealed class Options
    {
        /// <summary>The app's SDK key (ipsk_…) from the IdlePay dashboard.</summary>
        public string Key { get; set; } = "";
        /// <summary>A private folder the SDK keeps its token and state in (keep it out of backups).</summary>
        public string DataDir { get; set; } = "";
        /// <summary>True once the user agreed to share their connection; Start refuses otherwise.</summary>
        public bool Consent { get; set; }
        /// <summary>A stable id of this install of the app; empty for the OS machine id.</summary>
        public string DeviceId { get; set; } = "";
        /// <summary>The device's name in the IdlePay dashboard; empty for the OS.</summary>
        public string Name { get; set; } = "";
        /// <summary>Stop sharing for the rest of the UTC day after this much traffic (0 = no limit).</summary>
        public int MaxDailyMB { get; set; }
        /// <summary>Overrides IdlePay's API, for testing.</summary>
        public string ApiUrl { get; set; } = "";
    }

    /// <summary>What <see cref="Sdk.Status"/> reports.</summary>
    public sealed class State
    {
        public bool Running { get; init; }
        /// <summary>connecting, checking, online, duplicate, disabled, failed, offline, paused or stopped.</summary>
        public string Value { get; init; } = "";
        public string Message { get; init; } = "";
        public string PublicIp { get; init; } = "";
        public int DeviceId { get; init; }
    }

    /// <summary>The IdlePay SDK.</summary>
    public static class Sdk
    {
        private const string Lib = "idlepay";

        [DllImport(Lib, CallingConvention = CallingConvention.Cdecl)]
        private static extern IntPtr IdlePayStart(byte[] options);

        [DllImport(Lib, CallingConvention = CallingConvention.Cdecl)]
        private static extern void IdlePayStop();

        [DllImport(Lib, CallingConvention = CallingConvention.Cdecl)]
        private static extern void IdlePaySetPaused(int paused);

        [DllImport(Lib, CallingConvention = CallingConvention.Cdecl)]
        private static extern void IdlePayReconnect();

        [DllImport(Lib, CallingConvention = CallingConvention.Cdecl)]
        private static extern IntPtr IdlePayStatus();

        [DllImport(Lib, CallingConvention = CallingConvention.Cdecl)]
        private static extern void IdlePayFree(IntPtr s);

        /// <summary>Starts sharing in the background.</summary>
        /// <exception cref="InvalidOperationException">The SDK can't start (no consent, a wrong key...).</exception>
        public static void Start(Options o)
        {
            var json = JsonSerializer.Serialize(new Dictionary<string, object>
            {
                ["key"] = o.Key, ["data_dir"] = o.DataDir, ["consent"] = o.Consent, ["device_id"] = o.DeviceId,
                ["name"] = o.Name, ["max_daily_mb"] = o.MaxDailyMB, ["api_url"] = o.ApiUrl,
            });
            var err = Take(IdlePayStart(Encoding.UTF8.GetBytes(json + "\0")));
            if (err != null)
            {
                throw new InvalidOperationException(err);
            }
        }

        /// <summary>Stops sharing.</summary>
        public static void Stop() => IdlePayStop();

        /// <summary>Pauses (on a metered network, on battery...) or resumes sharing.</summary>
        public static void SetPaused(bool paused) => IdlePaySetPaused(paused ? 1 : 0);

        /// <summary>Connects again at once; call it when the network changed.</summary>
        public static void Reconnect() => IdlePayReconnect();

        /// <summary>The connection's state.</summary>
        public static State Status()
        {
            using var doc = JsonDocument.Parse(Take(IdlePayStatus()) ?? "{}");
            var r = doc.RootElement;
            return new State
            {
                Running = r.TryGetProperty("running", out var running) && running.GetBoolean(),
                Value = r.TryGetProperty("state", out var state) ? state.GetString() ?? "" : "",
                Message = r.TryGetProperty("message", out var msg) ? msg.GetString() ?? "" : "",
                PublicIp = r.TryGetProperty("public_ip", out var ip) ? ip.GetString() ?? "" : "",
                DeviceId = r.TryGetProperty("device_id", out var id) ? id.GetInt32() : 0,
            };
        }

        private static string? Take(IntPtr p)
        {
            if (p == IntPtr.Zero)
            {
                return null;
            }
            try
            {
                return Marshal.PtrToStringUTF8(p);
            }
            finally
            {
                IdlePayFree(p);
            }
        }
    }
}
