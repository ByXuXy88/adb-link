import unittest,time
from status import State,send
from unittest.mock import patch

def event(kind,**extra):return {'type':'event_msg','payload':{'type':kind,**extra}}
def item(typ,**extra):return event('item_completed',item={'type':typ,**extra})

class StateTests(unittest.TestCase):
    def test_completion(self):
        s=State();s.event(event('task_complete'));self.assertEqual(s.color,'red');s.event(event('task_started'));self.assertEqual(s.color,'blue')
    def test_question_survives_turn_end(self):
        s=State();s.set('yellow');s.event(item('Reasoning'));s.event(event('task_complete'));self.assertEqual(s.color,'yellow')
        s.event(item('UserMessage'));self.assertEqual(s.color,'blue');self.assertFalse(s.pending)
    def test_final(self):
        s=State();s.event(item('AgentMessage',phase='final'));self.assertEqual(s.color,'red')
    def test_interruption(self):
        s=State();s.event(event('turn_aborted'));self.assertEqual(s.color,'red')
    def test_idle_fails_closed(self):
        s=State();s.progress=time.monotonic()-181;s.expire();self.assertEqual(s.color,'red')
        s.event(item('Reasoning'));self.assertEqual(s.color,'blue')
    def test_confirmed_limit(self):
        s=State();s.event(event('token_count',rate_limits={'rate_limit_reached_type':'weekly'}));self.assertEqual((s.color,s.reason),('red','limit'))
    def test_high_usage_alone_not_stopped(self):
        s=State();s.event(event('token_count',rate_limits={'primary':{'used_percent':100},'rate_limit_reached_type':None}));self.assertEqual(s.color,'blue')
    def test_ignore_unrelated_payloads(self):
        s=State();s.event({'type':'response_item','payload':{'type':'message','content':'private'}});self.assertEqual(s.color,'blue')
    def test_unrelated_progress_does_not_clear_question(self):
        s=State();s.set('yellow');s.event(item('CommandExecution'));self.assertEqual(s.color,'yellow')
    def test_question_event(self):
        s=State();s.event(item('RequestUserInput'));self.assertEqual(s.color,'yellow')
    def test_stopped_does_not_restart_on_late_item(self):
        s=State();s.event(event('task_complete'));s.event(item('Reasoning'));self.assertEqual(s.color,'red')

    def test_foreground_survives_background_metadata(self):
        s=State();s.set('purple');s.event(item('CommandExecution'));s.event(item('Reasoning'));self.assertEqual((s.color,s.reason),('purple','foreground'))
    def test_explicit_background_leaves_foreground(self):
        s=State();s.set('purple');s.set('blue');self.assertEqual((s.color,s.reason),('blue','working'))
    def test_question_and_finish_override_foreground(self):
        s=State();s.set('purple');s.event(item('RequestUserInput'));self.assertEqual(s.color,'yellow');s.event(item('UserMessage'));self.assertEqual(s.color,'blue');s.set('purple');s.event(event('task_complete'));self.assertEqual(s.color,'red')
    def test_tool_lifecycle_refreshes_without_inspecting_content(self):
        s=State();s.progress=time.monotonic()-181;s.event({'type':'response_item','payload':{'type':'custom_tool_call'}});s.expire();self.assertEqual(s.color,'blue')
    def test_late_tool_cannot_restart_finished_session(self):
        s=State();s.event(event('task_complete'));s.event({'type':'response_item','payload':{'type':'custom_tool_call_output'}});self.assertEqual(s.color,'red')

    def test_new_tool_recovers_idle_state_but_not_completed_turn(self):
        s=State();s.progress=time.monotonic()-181;s.expire();s.event({'type':'response_item','payload':{'type':'custom_tool_call'}});self.assertEqual(s.color,'blue')
    def test_soft_stop_recovers_without_arming_or_overriding_hide(self):
        s=State()
        with patch('status.adb',side_effect=['Broadcast completed: result=2','Starting service']) as bridge:
            send(s)
            self.assertEqual(bridge.call_count,2)
            args=bridge.call_args_list[1].args
            self.assertIn('recover',args)
            self.assertNotIn('arm',args)
    def test_hidden_or_manually_stopped_does_not_restart(self):
        with patch('status.adb',return_value='Broadcast completed: result=0') as bridge:
            with self.assertRaises(RuntimeError):send(State())
            self.assertEqual(bridge.call_count,1)
    def test_updates_use_foreground_broadcast_delivery(self):
        with patch('status.adb',return_value='Broadcast completed: result=1') as bridge:
            send(State());self.assertIn('--receiver-foreground',bridge.call_args.args)

if __name__=='__main__':unittest.main()
